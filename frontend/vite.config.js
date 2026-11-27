import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

export default defineConfig({
  plugins: [react()],
  server: { port: 5173 },
  build: {
    // Keep SVG art as real files. Vite would inline small SVGs as URL-encoded data URIs, which Phaser's
    // loader (this.load.svg) cannot read: it expects base64, so the maze sprites failed in production builds.
    assetsInlineLimit: (filePath) => (filePath.endsWith('.svg') ? false : undefined),
  },
});
