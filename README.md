# Example plugin: OH Connectivity Check Plugin

Example Open Hospital plugin that checks whether the OH server can reach the
Open Hospital configuration endpoint on the internet and exposes the result as
a UI banner.

The plugin is a reference implementation for:

- `EXTERNAL_INTEGRATION`
- `UI_COMPONENT_OVERRIDE`
- server-side external HTTP access through the plugin context allowlist
- frontend runtime contribution through the `header.banner` slot

## Plugin Descriptor

Main class:

```text
org.isf.plugin.connectivity.ConnectivityPlugin
```

Plugin ID:

```text
org.isf.plugin.connectivity
```

Version:

```text
1.0.0
```

Minimum Open Hospital core version:

```text
1.15.0
```

The descriptor is declared in
`src/main/java/org/isf/plugin/connectivity/ConnectivityPlugin.java`.

## What It Does

When the plugin starts, it checks:

```text
https://conf.open-hospital.org/oh-conf.json
```

The check is performed server-side through:

```java
ctx.httpClient().get(CHECK_URL);
```

This is important because the request goes through the Open Hospital plugin
HTTP client, which can enforce the external connection allowlist declared by
the plugin manifest.

The plugin stores the latest check result as one of:

- `UNKNOWN`
- `OK`
- `TIMEOUT`
- `ERROR`

The frontend banner can trigger the check again through the API proxy endpoint:

```text
/plugins/org.isf.plugin.connectivity/proxy/openHospitalConf/oh-conf.json
```

## External Connection

The plugin declares one outbound external connection:

| Key | Protocol | Host | Port | Purpose |
| --- | --- | --- | --- | --- |
| `openHospitalConf` | `HTTPS` | `conf.open-hospital.org` | `443` | Fetch OH configuration to verify internet connectivity |

## UI Contribution

The plugin contributes a banner to:

```text
header.banner
```

Descriptor declaration:

```java
UiContribution.builder()
    .bundle("connectivity/bundle.js", "connectivity")
    .slot(new SlotContribution("header.banner", SlotMode.APPEND, "./ConnectivityBanner"))
    .build()
```

Webpack Module Federation exposes:

```text
./ConnectivityBanner
```

from:

```text
frontend/src/ConnectivityBanner.jsx
```

The banner exports metadata consumed by Open Hospital UI:

```js
export const id = 'connectivity';
export const dismissible = true;
export const priority = 10;
export const severity = 'success';
```

The host UI owns the dismiss button. The plugin banner itself only renders its
content and the `Re-check` action.

## Project Structure

```text
.
├── pom.xml
├── src
│   ├── main
│   │   ├── java/org/isf/plugin/connectivity/ConnectivityPlugin.java
│   │   └── resources/META-INF/services/org.isf.plugin.spi.OHPlugin
│   └── test/java/org/isf/plugin/connectivity/ConnectivityPluginTest.java
└── frontend
    ├── package.json
    ├── webpack.config.js
    └── src/ConnectivityBanner.jsx
```

## Build

Build Java code and run tests:

```bash
mvn clean test
```

Build the frontend, generate the manifest, and package the plugin ZIP:

```bash
mvn clean package -Ppackage-plugin
```

The ZIP is generated under:

```text
target/oh-connectivity-plugin-1.0.0.zip
```

## Frontend Development

Install frontend dependencies:

```bash
cd frontend
npm install
```

Run the standalone frontend dev server:

```bash
npm start
```

The dev server runs on:

```text
http://localhost:3002
```

Build the production frontend bundle:

```bash
npm run build
```

The production bundle is emitted to:

```text
frontend/dist
```

## Tests

The test suite verifies:

- plugin ID
- declared capabilities
- declared external connection
- `header.banner` slot contribution
- connectivity status enum values
- clean lifecycle stop

Run:

```bash
mvn test
```

## Notes

This plugin is intentionally small. Its purpose is to demonstrate the complete
path from a backend plugin descriptor to an approved external connection and a
runtime UI banner in Open Hospital UI.
