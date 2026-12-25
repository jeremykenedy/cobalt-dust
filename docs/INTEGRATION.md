# Host integration contract

| Field | Value |
| --- | --- |
| Saver ID | `cobalt-dust` |
| Repository | `jeremykenedy/cobalt-dust` |
| Package | `com.jeremykenedy.cobaltdust` |
| Dream | `com.jeremykenedy.cobaltdust/.CobaltDreamService` |
| Settings | `com.jeremykenedy.cobaltdust/.SettingsActivity` |
| APK | `cobalt-dust.apk` |
| Checksum | `cobalt-dust.apk.sha256` |
| Preview | `res/drawable-nodpi/screensaver_preview.jpg` |
| Schema | `content://com.jeremykenedy.cobaltdust.settings/schema` |
| Values | `content://com.jeremykenedy.cobaltdust.settings/settings` |

Use [the 1.0.0 release](https://github.com/jeremykenedy/cobalt-dust/releases/tag/v1.0.0) and verify the APK against its checksum. The signing certificate SHA256 is `52b8b0f44095096e506d9e57433d3b99203dc1448ccf69b3314cb9c8f3653627`.

Query the provider for accepted values, then write one key at a time. Settings apply when the next preview or dream begins.

```sh
adb -s YOUR_TV_IP:5555 shell content query --uri content://com.jeremykenedy.cobaltdust.settings/schema
adb -s YOUR_TV_IP:5555 shell content update --uri content://com.jeremykenedy.cobaltdust.settings/settings --bind key:s:palette --bind value:s:champagne
```

The provider exposes only visual preferences. Fire TV UI discovers the installed DreamService independently of its download catalog. For a new catalog pin, check the exact release size and digest, regenerate the preview from the reviewed scene, and verify selection, preview and Back on TV. The Toolkit registry uses the same ID, component and APK name.

The preview activity is `com.jeremykenedy.cobaltdust/.PreviewActivity`. API 23 is the minimum. The Apache-2.0 release APK has 70565 bytes. Its SHA-256 digest is `eec32755d4b312d2f70327890237a816bc8c84faa34db288aa2571d9883fe64d`.
