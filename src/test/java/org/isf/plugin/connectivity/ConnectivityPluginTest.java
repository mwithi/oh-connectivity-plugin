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

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.isf.plugin.connectivity.ConnectivityPlugin.ConnectivityStatus;
import org.isf.plugin.model.PluginCapability;
import org.isf.plugin.model.PluginDescriptor.ExternalConnection.Direction;
import org.isf.plugin.model.ui.SlotContribution;
import org.isf.plugin.model.ui.SlotContribution.SlotMode;
import org.isf.plugin.model.ui.UiContribution;
import org.isf.plugin.test.stub.StubPluginContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("ConnectivityPlugin")
class ConnectivityPluginTest {

    private StubPluginContext  ctx;
    private ConnectivityPlugin plugin;

    @BeforeEach
    void setUp() throws Exception {
        ctx = StubPluginContext.builder()
            .capabilities(List.of(
                PluginCapability.EXTERNAL_INTEGRATION,
                PluginCapability.UI_COMPONENT_OVERRIDE))
            .uiContribution(UiContribution.builder()
                .bundle("connectivity/bundle.js", "connectivity")
                .slot(new SlotContribution("header.banner", SlotMode.APPEND, "./ConnectivityBanner"))
                .build())
            .build();

        plugin = new ConnectivityPlugin();
        plugin.onStart(ctx);
    }

    @Test
    @DisplayName("descriptor declares correct pluginId")
    void descriptorHasCorrectPluginId() {
        assertThat(plugin.getDescriptor().getPluginId())
            .isEqualTo("org.isf.plugin.connectivity");
    }

    @Test
    @DisplayName("descriptor declares EXTERNAL_INTEGRATION and UI_COMPONENT_OVERRIDE")
    void descriptorDeclaresCapabilities() {
        assertThat(plugin.getDescriptor().getCapabilities())
            .contains(
                PluginCapability.EXTERNAL_INTEGRATION,
                PluginCapability.UI_COMPONENT_OVERRIDE);
    }

    @Test
    @DisplayName("descriptor declares external connection to conf.open-hospital.org:443")
    void descriptorDeclaresExternalConnection() {
        assertThat(plugin.getDescriptor().getExternalConnections())
            .anySatisfy(conn -> {
                assertThat(conn.host()).isEqualTo("conf.open-hospital.org");
                assertThat(conn.port()).isEqualTo(443);
                assertThat(conn.protocol()).isEqualTo("HTTPS");
                assertThat(conn.direction()).isEqualTo(Direction.OUTBOUND);
            });
    }

    @Test
    @DisplayName("descriptor declares slot contribution to header.banner")
    void descriptorDeclaresSlotContribution() {
        assertThat(plugin.getDescriptor().getUiContribution()).isNotNull();
        assertThat(plugin.getDescriptor().getUiContribution().getSlots())
            .anySatisfy(slot -> {
                assertThat(slot.slotId()).isEqualTo("header.banner");
                assertThat(slot.mode()).isEqualTo(SlotMode.APPEND);
            });
    }

    @Test
    @DisplayName("initial status is not null after onStart")
    void initialStatusIsNotNull() {
        assertThat(plugin.getStatus()).isNotNull();
    }

    @Test
    @DisplayName("onStop completes without exception")
    void onStopCompletesCleanly() {
        plugin.onStop(ctx);
    }

    @Test
    @DisplayName("ConnectivityStatus enum has all expected values")
    void connectivityStatusEnumValues() {
        assertThat(ConnectivityStatus.values())
            .containsExactlyInAnyOrder(
                ConnectivityStatus.UNKNOWN,
                ConnectivityStatus.OK,
                ConnectivityStatus.TIMEOUT,
                ConnectivityStatus.ERROR);
    }
}
