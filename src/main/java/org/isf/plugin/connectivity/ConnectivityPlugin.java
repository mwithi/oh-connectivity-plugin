/*
 * Open Hospital (www.open-hospital.org)
 * Copyright © 2006-2026 Informatici Senza Frontiere (info@informaticisenzafrontiere.org)
 *
 * Open Hospital is a free and open source software for healthcare data management.
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * https://www.gnu.org/licenses/gpl-3.0-standalone.html
 */
package org.isf.plugin.connectivity;

import java.util.List;

import org.isf.plugin.model.PluginCapability;
import org.isf.plugin.model.PluginDescriptor;
import org.isf.plugin.model.PluginDescriptor.ExternalConnection;
import org.isf.plugin.model.PluginDescriptor.ExternalConnection.Direction;
import org.isf.plugin.model.ui.SlotContribution;
import org.isf.plugin.model.ui.SlotContribution.SlotMode;
import org.isf.plugin.model.ui.UiContribution;
import org.isf.plugin.registry.PluginContext;
import org.isf.plugin.spi.OHPlugin;
import org.isf.plugin.spi.OHPluginLifecycleException;

/**
 * OH Connectivity Check Plugin.
 *
 * <p>
 * At startup, attempts to reach {@code https://conf.open-hospital.org/oh-conf.json} via {@code ctx.httpClient()} — the allowlist-enforced HTTP client provided
 * by the plugin context. The result is stored and exposed via {@code GET /api/connectivity/status} (served by {@code ConnectivityController} in API).
 *
 * <p>
 * The React frontend banner reads that endpoint and displays whether the OH server can reach the internet.
 */
public class ConnectivityPlugin implements OHPlugin {

	public static final String PLUGIN_ID = "org.isf.plugin.connectivity";
	public static final String CHECK_URL = "https://conf.open-hospital.org/oh-conf.json";

	private static final PluginDescriptor DESCRIPTOR = PluginDescriptor.builder()
		.pluginId(PLUGIN_ID)
		.version("1.0.0")
		.name("OH Connectivity Check")
		.description("Shows a banner indicating whether the OH server can reach " +
			"the Open Hospital configuration endpoint on the internet.")
		.vendor("Informatici Senza Frontiere")
		.entryPoint("org.isf.plugin.connectivity.ConnectivityPlugin")
		.minCoreVersion("1.15.0")
		.capabilities(List.of(
			PluginCapability.EXTERNAL_INTEGRATION,
			PluginCapability.UI_COMPONENT_OVERRIDE))
		.externalConnections(List.of(
			new ExternalConnection(
				"openHospitalConf", "conf.open-hospital.org", 443, "HTTPS",
				"Fetch OH configuration to verify internet connectivity",
				Direction.OUTBOUND)))
		.uiContribution(UiContribution.builder()
			.bundle("connectivity/bundle.js", "connectivity")
			.slot(new SlotContribution("header.banner", SlotMode.APPEND, "./ConnectivityBanner"))
			.build())
		.build();

	// -------------------------------------------------------------------------

	private volatile ConnectivityStatus lastStatus = ConnectivityStatus.UNKNOWN;
	private PluginContext ctx;

	// -------------------------------------------------------------------------

	@Override
	public PluginDescriptor getDescriptor() {
		return DESCRIPTOR;
	}

	@Override
	public void onStart(PluginContext ctx) throws OHPluginLifecycleException {
		this.ctx = ctx;
		ctx.logger().info("ConnectivityPlugin started — checking {}", CHECK_URL);
		performCheck();
	}

	@Override
	public void onStop(PluginContext ctx) {
		ctx.logger().info("ConnectivityPlugin stopped");
	}

	// -------------------------------------------------------------------------
	// Public API — called by ConnectivityController in openhospital-api
	// -------------------------------------------------------------------------

	public ConnectivityStatus getStatus() {
		return lastStatus;
	}

	public ConnectivityStatus check() {
		performCheck();
		return lastStatus;
	}

	// -------------------------------------------------------------------------

	private void performCheck() {
		try {
			ctx.httpClient().get(CHECK_URL);
			lastStatus = ConnectivityStatus.OK;
			ctx.logger().info("Connectivity check OK — {}", CHECK_URL);
		} catch (SecurityException e) {
			// Should never happen if the manifest ExternalConnection is correct
			lastStatus = ConnectivityStatus.ERROR;
			ctx.logger().error("Connectivity check blocked by allowlist: {}", e.getMessage());
		} catch (java.io.IOException e) {
			String msg = e.getMessage() != null ? e.getMessage() : "";
			if (msg.contains("timed out") || msg.contains("timeout")) {
				lastStatus = ConnectivityStatus.TIMEOUT;
				ctx.logger().warn("Connectivity check timed out — {}", CHECK_URL);
			} else {
				lastStatus = ConnectivityStatus.ERROR;
				ctx.logger().warn("Connectivity check failed — {}: {}", CHECK_URL, msg);
			}
		} catch (Exception e) {
			lastStatus = ConnectivityStatus.ERROR;
			ctx.logger().error("Connectivity check error — {}", e.getMessage());
		}
	}

	// -------------------------------------------------------------------------

	public enum ConnectivityStatus {
		/** Check not yet performed. */
		UNKNOWN,
		/** Connection succeeded — HTTP 2xx received. */
		OK,
		/** Connection timed out. */
		TIMEOUT,
		/** Connection failed — host unreachable or non-2xx response. */
		ERROR
	}
}
