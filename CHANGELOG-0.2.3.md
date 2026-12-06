# Wrid 0.2.3 — Native editor toolbar

## Changes
- Removed the additional custom Style/Font row above the editor.
- Kept the built-in JavaFX HTMLEditor toolbar as the only formatting toolbar.
- Added first-letter type-ahead navigation to native editor ComboBox controls.
  While the font-family dropdown is open, typing P or L selects a matching
  font rather than inserting those characters into manuscript content.

## Upgrade
Copy the updated `src` folder into the existing Git branch, preserving `.git`,
local .wrid projects, and personal files. Refresh the Gradle project in Eclipse.
