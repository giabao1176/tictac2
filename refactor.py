import os
import shutil

base_dir = r"d:\laptrinhdidongh\Material\Project6\app\src\main\java\hcmute\edu\vn\dang_gia_huy"
manifest_path = r"d:\laptrinhdidongh\Material\Project6\app\src\main\AndroidManifest.xml"

file_map = {
    "GameService.kt": "services",
    "GameSoundService.kt": "services",
    "GameTimerService.kt": "services",
    "GameVibrationService.kt": "services",
    "GameNotificationService.kt": "services",
    "GameAIService.kt": "services",
    "GameUndoService.kt": "services",
    "GameHistoryProvider.kt": "providers",
    "GameHistoryDbHelper.kt": "providers",
    "GameMoveHistoryProvider.kt": "providers",
    "GameMoveHistoryDbHelper.kt": "providers",
    "GameStatsProvider.kt": "providers",
    "GameStatsDbHelper.kt": "providers",
    "GameExportHelper.kt": "utils",
    "HeadsetReceiver.kt": "receivers",
    "MainActivity.kt": "ui",
}

# Create dirs
for subpkg in set(file_map.values()):
    os.makedirs(os.path.join(base_dir, subpkg), exist_ok=True)

# Process .kt files
for filename, subpkg in file_map.items():
    filepath = os.path.join(base_dir, filename)
    if not os.path.exists(filepath):
        print(f"File not found: {filename}")
        continue
    
    with open(filepath, "r", encoding="utf-8") as f:
        content = f.read()
    
    # Replace package declaration
    old_pkg = "package hcmute.edu.vn.dang_gia_huy"
    new_pkg = f"package hcmute.edu.vn.dang_gia_huy.{subpkg}\n\n" \
              f"import hcmute.edu.vn.dang_gia_huy.R\n" \
              f"import hcmute.edu.vn.dang_gia_huy.databinding.*\n" \
              f"import hcmute.edu.vn.dang_gia_huy.services.*\n" \
              f"import hcmute.edu.vn.dang_gia_huy.providers.*\n" \
              f"import hcmute.edu.vn.dang_gia_huy.receivers.*\n" \
              f"import hcmute.edu.vn.dang_gia_huy.ui.*\n" \
              f"import hcmute.edu.vn.dang_gia_huy.utils.*\n"
    
    content = content.replace(old_pkg, new_pkg)
    
    # Write to new location
    new_filepath = os.path.join(base_dir, subpkg, filename)
    with open(new_filepath, "w", encoding="utf-8") as f:
        f.write(content)
        
    # Remove old file
    os.remove(filepath)

# Process AndroidManifest.xml
if os.path.exists(manifest_path):
    with open(manifest_path, "r", encoding="utf-8") as f:
        manifest = f.read()

    # Replace android:name for each component
    manifest_replacements = {
        '".MainActivity"': '".ui.MainActivity"',
        '".GameService"': '".services.GameService"',
        '".GameSoundService"': '".services.GameSoundService"',
        '".GameTimerService"': '".services.GameTimerService"',
        '".GameVibrationService"': '".services.GameVibrationService"',
        '".GameNotificationService"': '".services.GameNotificationService"',
        '".GameAIService"': '".services.GameAIService"',
        '".GameUndoService"': '".services.GameUndoService"',
        '".GameHistoryProvider"': '".providers.GameHistoryProvider"',
        '".GameMoveHistoryProvider"': '".providers.GameMoveHistoryProvider"',
        '".GameStatsProvider"': '".providers.GameStatsProvider"',
        '".HeadsetReceiver"': '".receivers.HeadsetReceiver"',
    }

    for old, new in manifest_replacements.items():
        manifest = manifest.replace(old, new)

    with open(manifest_path, "w", encoding="utf-8") as f:
        f.write(manifest)

print("Refactoring completed.")
