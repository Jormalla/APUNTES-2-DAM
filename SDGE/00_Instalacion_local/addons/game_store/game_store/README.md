# Game Store — ejemplo de repaso (temática videojuegos)

Odoo 18 Community. Addon independiente: `game_store`.
Copia exacta de la estructura y los patrones de la solución **Kebab Shop** del profesor, con dos extras vistos en los tutoriales: **Many2many** (géneros, T02) y **herencia de CRM** (T06).

## Equivalencias con Kebab Shop

| Kebab Shop | Game Store |
|---|---|
| `kebab.order` (encargo) | `game.reservation` (reserva) |
| `kebab.order.line` · `order_id` | `game.reservation.line` · `reservation_id` |
| `pickup_at` | `pickup_date` |
| `kebab_kind`: main / side / drink / menu | `game_kind`: game / console / accessory / bundle |
| `kebab_main_id` / `kebab_side_id` / `kebab_drink_id` | `game_title_id` / `game_console_id` / `game_accessory_id` |
| `kebab_savings` | `game_savings` |
| Carta → Productos / Menús | Catálogo → Productos / Packs |
| Empleado / Responsable Kebab | Dependiente / Encargado Game Store |
| `kebab_order_ids` en contacto | `game_reservation_ids` + `game_gamertag`, `game_platform` |
| `kebab_order_id` en presupuesto | `game_reservation_id` |
| — | `game.genre` + `game_genre_ids` (Many2many) |
| — | `crm.lead`: `game_interest_id`, `game_units` + filtro de búsqueda |
| — | Acción de Reservas con `search_default_pending` y `sum` en la lista |

## Instalación

Copia la carpeta `game_store` dentro de `addons/`. Desde la carpeta del compose:

```bash
docker compose stop web
docker compose run --rm web odoo -d aulatec -i game_store --stop-after-init --no-http
docker compose start web
```

Para actualizar después, cambia `-i` por `-u`. Depende de `crm`: si CRM no está instalado, Odoo lo instala junto al módulo. Revisa el log antes de dar la instalación por buena.

## Archivos

```
game_store/
├── __manifest__.py
├── models/
│   ├── game_genre.py              _name     Many2many maestro
│   ├── product_template.py        _inherit  tipo, géneros, componentes, ahorro
│   ├── game_reservation.py        _name     estados, total, crear presupuesto
│   ├── game_reservation_line.py   _name     subtotal, onchange precio, constrains
│   ├── res_partner.py             _inherit  perfil jugador + reservas
│   ├── sale_order.py              _inherit  vínculo + unique
│   └── crm_lead.py                _inherit  juego de interés
├── security/   game_security.xml (grupos + reglas) · ir.model.access.csv
├── data/       game_product_data.xml (4 géneros, 6 productos, 2 packs)
├── demo/       game_demo.xml (1 contacto, 2 reservas)
└── views/      game_genre · product_template · game_reservation · res_partner · sale_order · crm_lead · game_menus
```

## Comprobaciones

1. **Catálogo:** Pack PS5 → ahorro 34,98 €. Cambia el Mando DualSense a 84,99 € → ahorro 44,98 €. Un pack sin accesorio no se guarda. Al cambiar el tipo de Pack a Videojuego se vacían los componentes.
2. **Reserva:** 1 Pack PS5 + 2 Zelda = 789,97 € sin impuestos. Cantidad 0 o precio negativo → error. Cambia el precio del catálogo: las líneas guardadas conservan su importe.
3. **Flujo:** una reserva vacía no empieza preparación. Prueba cada botón y la acción *Marcar como listas* con estados mezclados (solo cambian las que están En preparación).
4. **Presupuesto:** reserva pendiente con líneas → *Crear presupuesto* abre un presupuesto en borrador con las mismas líneas y precios. El botón desaparece y la pestaña Ventas lo muestra. El enlace aparece bajo el cliente en Ventas. Borra el presupuesto para poder generar otro.
5. **Seguridad:** crea dos dependientes y un encargado (Ajustes → Usuarios). Cada dependiente solo ve sus reservas y líneas; ninguno puede borrar una reserva; sí pueden borrar líneas. El encargado ve todo y accede a Configuración → Géneros. Prueba en incógnito, sin superusuario.
6. **Contactos / CRM:** pestaña Game Store en el contacto demo. En CRM, pestaña Game Store y filtro *Con videojuego de interés*.
7. **Datos:** `data` con noupdate; `demo` sin usuarios.

## Nota

Validación estática realizada (sintaxis Python y XML, campos usados en vistas, referencias y orden de carga). No se ha ejecutado en una instancia real de Odoo: instálalo y revisa el log.
