# Venu

### Developer Config

1. Create the following file `/app/src/main/res/values/developer-config.xml`

2. Inside that file add the following, replace `[MAPBOX_ACCESS_TOKEN_HERE]` with your token.

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources xmlns:tools="http://schemas.android.com/tools">
    <string name="mapbox_access_token" translatable="false" tools:ignore="UnusedResources">
        [MAPBOX_ACCESS_TOKEN_HERE]
    </string>
</resources>

```
