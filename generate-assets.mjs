/**
 * CukurIn App Icon & Splash Asset Generator
 * Generates all required Android icon sizes from source logo
 */
import sharp from 'sharp';
import path from 'path';
import { fileURLToPath } from 'url';

const __dirname = path.dirname(fileURLToPath(import.meta.url));
const RES = path.join(__dirname, 'android', 'app', 'src', 'main', 'res');
const SRC_ICON = path.join(__dirname, 'resources', 'icon-source.png');
const SRC_LOGO = path.join(__dirname, 'resources', 'logo-full.png');

// Density scale factors
const densities = {
  mdpi:    1,
  hdpi:    1.5,
  xhdpi:   2,
  xxhdpi:  3,
  xxxhdpi: 4,
};

// Base sizes (dp)
const ICON_SIZE = 48;         // ic_launcher base
const FOREGROUND_SIZE = 108;  // adaptive icon foreground base
const SAFE_ZONE = 72;         // safe zone within adaptive icon

async function generateMipmapIcons() {
  console.log('Generating mipmap launcher icons...');

  for (const [density, scale] of Object.entries(densities)) {
    const size = Math.round(ICON_SIZE * scale);
    const folder = path.join(RES, `mipmap-${density}`);

    // ic_launcher.png (square with rounded corners via mask)
    await sharp(SRC_ICON)
      .resize(size, size, { fit: 'contain', background: { r: 31, g: 51, b: 41, alpha: 1 } })
      .png()
      .toFile(path.join(folder, 'ic_launcher.png'));

    // ic_launcher_round.png (circular crop)
    const roundMask = Buffer.from(
      `<svg width="${size}" height="${size}">
        <circle cx="${size/2}" cy="${size/2}" r="${size/2}" fill="white"/>
      </svg>`
    );
    await sharp(SRC_ICON)
      .resize(size, size, { fit: 'contain', background: { r: 31, g: 51, b: 41, alpha: 1 } })
      .composite([{ input: roundMask, blend: 'dest-in' }])
      .png()
      .toFile(path.join(folder, 'ic_launcher_round.png'));

    // ic_launcher_foreground.png (adaptive icon foreground, logo in safe zone)
    const fgSize = Math.round(FOREGROUND_SIZE * scale);
    const safeSize = Math.round(SAFE_ZONE * scale);
    const padding = Math.round((FOREGROUND_SIZE - SAFE_ZONE) / 2 * scale);

    // Create foreground: transparent bg with logo centered in safe zone
    const logoResized = await sharp(SRC_ICON)
      .resize(safeSize, safeSize, { fit: 'contain', background: { r: 0, g: 0, b: 0, alpha: 0 } })
      .toBuffer();

    await sharp({
      create: {
        width: fgSize,
        height: fgSize,
        channels: 4,
        background: { r: 0, g: 0, b: 0, alpha: 0 },
      },
    })
      .composite([{ input: logoResized, left: padding, top: padding }])
      .png()
      .toFile(path.join(folder, 'ic_launcher_foreground.png'));

    console.log(`  ${density}: ${size}px icon, ${fgSize}px foreground`);
  }
}

async function generateSplashLogo() {
  console.log('Generating splash screen logo...');

  // Generate splash logo at 400x400 (suitable for xxxhdpi at ~200dp)
  await sharp(SRC_LOGO)
    .resize(400, 400, { fit: 'contain', background: { r: 0, g: 0, b: 0, alpha: 0 } })
    .png()
    .toFile(path.join(RES, 'drawable', 'splash_logo.png'));

  console.log('  splash_logo.png: 400x400');
}

async function main() {
  console.log('CukurIn Asset Generator');
  console.log('=======================\n');

  await generateMipmapIcons();
  await generateSplashLogo();

  console.log('\nAll assets generated successfully!');
}

main().catch(err => {
  console.error('Error:', err);
  process.exit(1);
});
