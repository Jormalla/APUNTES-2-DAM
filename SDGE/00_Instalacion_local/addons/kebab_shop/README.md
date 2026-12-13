# Kebab Shop — solución del encargo de repaso

Odoo 18 Community. Addon independiente: `kebab_shop`.

## Instalación

Copia `kebab_shop` directamente en `addons/` junto a los otros addons. Desde la carpeta del compose de clase:

```bash
docker compose stop web
docker compose run --rm web odoo -d aulatec -i kebab_shop --stop-after-init --no-http
docker compose start web
```

Para una actualización posterior sustituye `-i kebab_shop` por `-u kebab_shop`. No borres la base. También puedes usar `bash actualizar_pokestore.sh aulatec kebab_shop` para actualizar un módulo ya instalado. Comprueba los logs antes de dar por buena la instalación.

## Seguridad

El grupo Responsable Kebab incluye al administrador estándar (`base.user_admin`). Crea dos usuarios internos de prueba y asígnales Empleado Kebab; crea otro usuario con Responsable Kebab. No les concedas grupos de administrador ni grupos de Kebab adicionales a los empleados. Cierra sesión para probar cada perfil. Los grupos de Ventas y de creación de Productos se heredan de los grupos estándar, sin ACL adicionales para los modelos estándar. La edición posterior a Pendiente se limita en la interfaz, tal como pide el encargo; no se impone mediante una sobrescritura de write/unlink.

## Comprobaciones

1. Menú Kebab: ahorro 1 €. Cambia Patatas a 2,50 €; ahorro 1,50 €. Intenta guardar un menú sin bebida.
2. Encargo pendiente: 2 Menú Kebab + 1 Dürüm de pollo = 22,50 € antes de impuestos. Prueba cantidad 0 y precio negativo. Cambia el precio del catálogo y comprueba que las líneas guardadas conservan su importe.
3. Un encargo vacío no empieza preparación. Prueba cada transición y la acción múltiple con estados mezclados.
4. Genera un presupuesto pendiente con líneas, comprueba los precios guardados y el enlace desde Ventas. No se confirma ni se factura. Elimina el presupuesto con los permisos estándar de Ventas para poder generar otro. La restricción SQL unique y el método evitan dos presupuestos para un mismo encargo. No se duplica el vínculo al duplicar un presupuesto.
5. Comprueba que dos empleados no ven encargos ni líneas ajenos y que el responsable ve todos. Comprueba el One2many de Contactos. No utilices el modo superusuario para estas pruebas.
6. `data` contiene los seis productos iniciales. `demo` contiene un contacto y dos encargos sin usuarios de demostración. Los datos iniciales están marcados noupdate para no sobrescribir la carta al actualizar.

## Alcance

Los menús son productos normales con tres componentes; no kits de inventario. Los importes de cocina son sin impuestos. La fiscalidad de presupuestos es la estándar de Odoo. El proyecto no gestiona stock, cobros ni facturación.

Validación estática realizada sobre Python, XML, CSV, manifiesto y referencias locales. La instalación y las pruebas de comportamiento deben ejecutarse en una instancia Odoo 18.

## Lectura del código comentado

Los comentarios «AMPLIACIÓN» explican los patrones no desarrollados explícitamente en los materiales revisados de UD1/UD2, tutoriales 1–7 (incluidos 4B y 7 por fases), relaciones de ejercicios y documentos de XPath/seguridad. Los demás comentarios recuerdan conceptos ya trabajados. No hay funcionalidades desactivadas: las explicaciones acompañan al código ejecutable. El CSV se conserva sin comentarios para que Odoo pueda importarlo; sus permisos se explican en `security/kebab_security.xml`.

Esta versión conserva la lógica de la solución original: se han comparado los árboles sintácticos Python y los XML sin comentarios, además del CSV, para comprobar que la anotación no cambia el comportamiento. No se ha ejecutado en una instancia real de Odoo.
