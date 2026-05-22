const { ModuleFederationPlugin } = require('webpack').container;
const HtmlWebpackPlugin = require('html-webpack-plugin');
const path = require('path');

module.exports = (_env, argv) => {
  const isDev = argv.mode !== 'production';

  return {
    entry: isDev ? './src/dev/index.js' : './src/index.js',
    mode:  isDev ? 'development' : 'production',
    output: {
      filename:   'bundle.js',
      path:       path.resolve(__dirname, 'dist'),
      publicPath: isDev ? 'http://localhost:3002/' : 'auto',
      clean: true,
    },
    resolve: { extensions: ['.js', '.jsx'] },
    module: {
      rules: [{
        test: /\.jsx?$/,
        exclude: /node_modules/,
        use: {
          loader: 'babel-loader',
          options: { presets: ['@babel/preset-react'] },
        },
      }],
    },
    plugins: [
      new ModuleFederationPlugin({
        name: 'connectivity',
        filename: 'remoteEntry.js',
        exposes: { './ConnectivityBanner': './src/ConnectivityBanner.jsx' },
        shared: {
          react: { singleton: true, requiredVersion: '^18' },
          'react-dom': { singleton: true, requiredVersion: '^18' },
        },
      }),
      ...(isDev
        ? [
            new HtmlWebpackPlugin({
              template: './public/index.html',
              title: 'OH Connectivity Plugin — Dev',
            }),
          ]
        : []),
    ],
    devServer: {
      port: 3002,
      hot: true,
      headers: { 'Access-Control-Allow-Origin': '*' },
    },
    devtool: isDev ? 'eval-source-map' : false,
  };
};
