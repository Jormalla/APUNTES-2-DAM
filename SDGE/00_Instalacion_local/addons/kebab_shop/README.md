# Kebab Shop — módulo base

Addon inicial para Odoo 18 Community. Los archivos están creados y los imports conectados. No contiene modelos, campos, vistas, permisos ni datos resueltos.

Copia la carpeta `kebab_shop` directamente en `addons/`. Instala el módulo desde Aplicaciones o actualízalo si ya está instalado. No aparecerá un menú propio hasta que desarrolles las vistas y acciones.

Al completar cada archivo, incorpora su ruta en `data` o `demo` del manifiesto según corresponda. Carga los grupos y ACL antes de las vistas; define las acciones antes de los menús que las referencian. Los XML están vacíos y el CSV contiene solo la cabecera.

Para actualizar el módulo en el entorno Docker del aula (servicio `web`, base `aulatec`):

```bash
bash actualizar_pokestore.sh aulatec kebab_shop
```

Si no dispones de ese script, para el servicio y actualiza con:

```bash
docker compose stop web
docker compose run --rm web odoo -d aulatec -u kebab_shop --stop-after-init --no-http
docker compose start web
```

No elimines volúmenes ni la base de datos. Consulta el registro de actualización si aparece un error.
