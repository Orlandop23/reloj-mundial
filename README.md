# Reloj Mundial (app Android nativa) — OZD Technologies

Widget de pantalla de inicio con tres ciudades a elegir (de fábrica Bogotá, Madrid y Melbourne): tapa negra con foil esmeralda, láminas de día y de noche, serpiente alrededor de la hora de la lámina del medio, UTC junto a cada hora, alba/ocaso y barra de luz del día.

- `shared/`: dibujos (Art), sol (Sun), distribución (Plan) y las 49 ciudades (Cities), en Java puro; los usan el widget y la vista previa.
- `android/`: widget (WorldClockWidget), panel de ciudades (PickerActivity), pantalla de la app (MainActivity) y puente de dibujo (AndroidG).
- `preview/`: vista previa en escritorio (Java AWT) y generación del ícono y la imagen del selector.
- `test/`: prueba de humo con Robolectric que infla y dibuja el widget en 5 tamaños.
- `res/`, `AndroidManifest.xml`: recursos; los layouts los genera `gen_layouts.py`.
- `build.sh`: compila con las herramientas Android de Ubuntu (apt: android-sdk-build-tools, android-sdk-platform-23, dalvik-exchange, apksigner, zipalign). Necesita KEYSTORE y KEYPASS_FILE.

minSdk 26, targetSdk 34. La firma NO va en el repositorio.

## Compilar

```
sudo apt-get install android-sdk-build-tools android-sdk-platform-23 dalvik-exchange apksigner zipalign
KEYSTORE=/ruta/reloj-mundial.jks KEYPASS_FILE=/ruta/clave.txt ./build.sh
```

## Prueba de humo (Robolectric)

Después de `./build.sh` (usa `build/base.apk`): `cd test && mvn -o test -Drobolectric.sdks=/carpeta/con/android-all-instrumented-*.jar`.
Las clases `androidx.test` del test son reemplazos mínimos porque Google Maven no estaba disponible.

## Historial

- 1.0 (23-dic-2026): primera versión nativa, probada en Redmi 15C.
- 1.1 (24-dic-2026): tocar una lámina abre el panel para elegir entre 49 ciudades (buscador sin tildes, orden alfabético, país y UTC); UTC actual junto a cada hora; la serpiente queda en la lámina del medio.
