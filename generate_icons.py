"""
Generate Android app icons from source image
"""
from PIL import Image
import os

# Paths
SOURCE_PATH = r"D:\GILANG\KULIAH\SEMESTER 6\cukurin-mobile\resources\icon-source.png"
ANDROID_RES_PATH = r"D:\GILANG\KULIAH\SEMESTER 6\cukurin-mobile\android\app\src\main\res"

# Android icon sizes (density -> size in pixels)
ICON_SIZES = {
    "mdpi": 48,
    "hdpi": 72,
    "xhdpi": 96,
    "xxhdpi": 144,
    "xxxhdpi": 192
}

# Adaptive icon foreground sizes (108dp base, scaled by density)
FOREGROUND_SIZES = {
    "mdpi": 108,
    "hdpi": 162,
    "xhdpi": 216,
    "xxhdpi": 324,
    "xxxhdpi": 432
}

def resize_and_save(img, size, output_path):
    """Resize image and save to path"""
    # Create a copy to avoid modifying original
    img_copy = img.copy()
    
    # Resize with high quality
    img_resized = img_copy.resize((size, size), Image.Resampling.LANCZOS)
    
    # Ensure directory exists
    os.makedirs(os.path.dirname(output_path), exist_ok=True)
    
    # Save as PNG
    img_resized.save(output_path, "PNG", optimize=True)
    print(f"Created: {output_path} ({size}x{size})")

def create_adaptive_foreground(img, size, output_path):
    """Create adaptive icon foreground with proper padding"""
    # Calculate safe zone (72dp out of 108dp total)
    safe_zone_ratio = 72 / 108
    logo_size = int(size * safe_zone_ratio)
    padding = (size - logo_size) // 2
    
    # Resize logo to safe zone size
    img_resized = img.resize((logo_size, logo_size), Image.Resampling.LANCZOS)
    
    # Create canvas with padding
    canvas = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    
    # Paste logo in center
    canvas.paste(img_resized, (padding, padding), img_resized if img_resized.mode == "RGBA" else None)
    
    # Ensure directory exists
    os.makedirs(os.path.dirname(output_path), exist_ok=True)
    
    # Save
    canvas.save(output_path, "PNG", optimize=True)
    print(f"Created foreground: {output_path} ({size}x{size}, logo: {logo_size}x{logo_size}, padding: {padding})")

def create_round_icon(img, size, output_path):
    """Create circular icon"""
    # Resize first
    img_resized = img.resize((size, size), Image.Resampling.LANCZOS)
    
    # Create circular mask
    mask = Image.new("L", (size, size), 0)
    from PIL import ImageDraw
    draw = ImageDraw.Draw(mask)
    draw.ellipse((0, 0, size, size), fill=255)
    
    # Apply mask
    img_round = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    img_round.paste(img_resized, (0, 0), mask)
    
    # Ensure directory exists
    os.makedirs(os.path.dirname(output_path), exist_ok=True)
    
    # Save
    img_round.save(output_path, "PNG", optimize=True)
    print(f"Created round: {output_path} ({size}x{size})")

def main():
    print("Generating Android app icons...\n")
    
    # Load source image
    print(f"Loading source: {SOURCE_PATH}")
    source_img = Image.open(SOURCE_PATH)
    
    # Convert to RGBA if needed
    if source_img.mode != "RGBA":
        source_img = source_img.convert("RGBA")
    
    print(f"Source size: {source_img.size[0]}x{source_img.size[1]}\n")
    
    # Generate icons for each density
    for density, size in ICON_SIZES.items():
        mipmap_dir = os.path.join(ANDROID_RES_PATH, f"mipmap-{density}")
        
        # Standard launcher icon (ic_launcher.png)
        output_path = os.path.join(mipmap_dir, "ic_launcher.png")
        resize_and_save(source_img, size, output_path)
        
        # Round icon (ic_launcher_round.png)
        output_path = os.path.join(mipmap_dir, "ic_launcher_round.png")
        create_round_icon(source_img, size, output_path)
    
    print("\nGenerating adaptive icon foregrounds...\n")
    
    # Generate adaptive icon foregrounds
    for density, size in FOREGROUND_SIZES.items():
        mipmap_dir = os.path.join(ANDROID_RES_PATH, f"mipmap-{density}")
        
        # Foreground icon (ic_launcher_foreground.png)
        output_path = os.path.join(mipmap_dir, "ic_launcher_foreground.png")
        create_adaptive_foreground(source_img, size, output_path)
    
    print("\nAll icons generated successfully!")
    print(f"\nIcons saved to: {ANDROID_RES_PATH}")

if __name__ == "__main__":
    main()
