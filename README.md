# Space Charge

A screen saver that runs while your Android phone charges: a simulated black
hole and a spacecraft in a looping 2160x3840 (4K) video, with the time, battery
percentage and time to full on top.

## Get the APK

### Option A: GitHub builds it (nothing to install on your computer)
1. Create a new repository on github.com.
2. Unzip this project and upload the **contents** of the SpaceCharge folder.
   Check that `.github/workflows/build.yml` got uploaded. Macs hide that folder
   (press Cmd+Shift+. to show it). You can also create the file on GitHub with
   "Add file > Create new file" and paste it in.
3. Open the **Actions** tab and wait for "Build APK" to finish.
4. Open that run and download **SpaceCharge-apk**. Unzip it to get `app-debug.apk`.

### Option B: Android Studio
1. Open the SpaceCharge folder in an up-to-date Android Studio.
2. Plug in your phone with USB debugging on, then press Run.

## Turn it on
1. Install the APK and allow installs from your file manager or browser if asked.
2. Open **Space Charge** and tap **Set as screen saver**.
3. Choose **Space Charge**, and set "When to start" to **While charging**.
   On most phones this is under Settings > Display > Screen saver.
4. Plug in and let the screen time out. Do not press the power button.

## Good to know
- Android starts screen savers when the screen times out, not the instant you
  plug in. It does not replace your phone maker's own plug-in animation.
- Menu names differ between phone brands.
- The film is `app/src/main/res/raw/loop.mp4`. Text is drawn by `HudView.java`.
- Phone screens with fewer pixels than 4K scale the video down.
