# Kebab Shop (kebab_shop)

Addon de Odoo 18 Community para Kebab Alhambra: carta, menús, encargos de
recogida y presupuestos de grupo en Ventas.

## Instalación

    odoo -d TU_BASE -i kebab_shop        # primera vez
    odoo -d TU_BASE -u kebab_shop        # actualizar

## Grupos

- **Empleado Kebab**: ve y gestiona solo sus encargos; no puede borrar encargos.
- **Responsable Kebab**: ve y gestiona todos; puede borrar. El administrador lo recibe al instalar.

## Estructura

- `models/`: product.template, res.partner, sale.order, kebab.order, kebab.order.line
- `security/`: grupos, reglas de registro y permisos de acceso
- `data/`: carta inicial (se carga también sin demo)
- `demo/`: contacto y dos encargos de ejemplo
- `views/`: vistas, acciones y menús
