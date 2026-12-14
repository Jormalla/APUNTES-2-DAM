# Snippets Kebab Shop · Odoo 18

Código de la solución del profesor (`kebab_shop`), troceado por patrón. **(A)** = ampliación (no visto explícitamente en clase).

## Necesito → snippet

| Necesito | Snippet | Archivo |
|---|---|---|
| Manifiesto e imports | [S01](#s01) | `__manifest__.py`, `__init__.py` |
| Modelo propio | [S02](#s02) | `models/kebab_order.py` |
| Ampliar modelo estándar | [S03](#s03) | `models/product_template.py` |
| Padre ↔ líneas (Many2one + One2many) | [S04](#s04) | order / order_line |
| Many2one con desplegable filtrado | [S05](#s05) | product_template / order_line |
| Calculado (mismo registro / suma de líneas / otro registro) | [S06](#s06) | — |
| Onchange (proponer / limpiar) | [S07](#s07) | — |
| Constrains | [S08](#s08) | — |
| Botones de estado | [S09](#s09) | `kebab_order.py` |
| Botón que crea presupuesto y lo abre | [S10](#s10) | `kebab_order.py` |
| Vínculo con Ventas + unique | [S11](#s11) | `sale_order.py` |
| One2many en Contactos | [S12](#s12) | `res_partner.py` |
| Lista con badge y colores | [S13](#s13) | `kebab_order_views.xml` |
| Formulario con header y statusbar | [S14](#s14) | `kebab_order_views.xml` |
| Líneas editables + total abajo | [S15](#s15) | `kebab_order_views.xml` |
| One2many solo consulta | [S16](#s16) | order / partner views |
| Búsqueda | [S17](#s17) | views |
| Acción de ventana | [S18](#s18) | views |
| Acción de servidor (varios registros) | [S19](#s19) | `kebab_order_views.xml` |
| Pestaña en formulario estándar + bloque condicional | [S20](#s20) | `product_template_views.xml` |
| Lista propia sobre modelo estándar | [S21](#s21) | `product_template_views.xml` |
| Acción con filtro, valor por defecto y vistas concretas | [S22](#s22) | `product_template_views.xml` |
| Pestaña en Contactos | [S23](#s23) | `res_partner_views.xml` |
| Campo detrás de otro en Ventas | [S24](#s24) | `sale_order_views.xml` |
| Menús | [S25](#s25) | `kebab_menus.xml` |
| Grupos | [S26](#s26) | `kebab_security.xml` |
| Reglas de registro | [S27](#s27) | `kebab_security.xml` |
| CSV | [S28](#s28) | `ir.model.access.csv` |
| Data | [S29](#s29) | `data/kebab_product_data.xml` |
| Demo | [S30](#s30) | `demo/kebab_demo.xml` |
| Chuleta (atributos, XML IDs, orden) | [S31](#s31) | — |

---

<a id="s01"></a>
## S01 · Manifiesto e imports
```python
{
    "name": "Kebab Shop",
    "version": "18.0.1.0.0",
    "summary": "Gestión de una tienda de kebabs",
    "category": "Sales",
    "license": "LGPL-3",
    "depends": ["base", "product", "sale", "sales_team"],
    "data": [
        "security/kebab_security.xml",      # grupos antes del CSV
        "security/ir.model.access.csv",
        "data/kebab_product_data.xml",
        "views/product_template_views.xml",
        "views/kebab_order_views.xml",
        "views/res_partner_views.xml",
        "views/sale_order_views.xml",
        "views/kebab_menus.xml",            # menús al final
    ],
    "demo": ["demo/kebab_demo.xml"],
    "application": True,
    "installable": True,
}
```
```python
# __init__.py
from . import models
```
```python
# models/__init__.py
from . import product_template
from . import kebab_order
from . import kebab_order_line
from . import res_partner
from . import sale_order
```

<a id="s02"></a>
## S02 · Modelo propio
```python
from odoo import api, fields, models
from odoo.exceptions import UserError


class KebabOrder(models.Model):
    _name = "kebab.order"
    _description = "Encargo Kebab Shop"
    _order = "pickup_at asc, id asc"

    name = fields.Char(string="Referencia", required=True)
    partner_id = fields.Many2one(
        "res.partner", string="Cliente", required=True, ondelete="restrict",
    )
    pickup_at = fields.Datetime(string="Recogida", required=True)
    state = fields.Selection([
        ("pending", "Pendiente"),
        ("preparing", "En preparación"),
        ("ready", "Listo"),
        ("delivered", "Entregado"),
        ("cancelled", "Cancelado"),
    ], string="Estado", required=True, default="pending")
    notes = fields.Text(string="Observaciones")
```

<a id="s03"></a>
## S03 · Ampliar modelo estándar
```python
from odoo import api, fields, models
from odoo.exceptions import ValidationError


class ProductTemplate(models.Model):
    _inherit = "product.template"                    # sin _name · sin línea en CSV

    kebab_kind = fields.Selection([
        ("main", "Plato"),
        ("side", "Acompañamiento"),
        ("drink", "Bebida"),
        ("menu", "Menú"),
    ], string="Tipo Kebab Shop")                     # opcional: sin default
```

<a id="s04"></a>
## S04 · Padre ↔ líneas
```python
# kebab_order_line.py  → HIJO: Many2one
class KebabOrderLine(models.Model):
    _name = "kebab.order.line"
    _description = "Línea de encargo Kebab Shop"

    order_id = fields.Many2one(
        "kebab.order", string="Encargo", required=True, ondelete="cascade",
    )
    quantity = fields.Integer(string="Cantidad", required=True, default=1)
    unit_price = fields.Float(string="Precio unitario")   # Float normal: conserva el precio
    subtotal = fields.Float(string="Subtotal", compute="_compute_subtotal", store=True)
```
```python
# kebab_order.py  → PADRE: One2many (modelo hijo, Many2one del hijo)
    line_ids = fields.One2many("kebab.order.line", "order_id", string="Artículos")
    amount_total = fields.Float(string="Total sin impuestos",
                                compute="_compute_amount_total", store=True)
```

| Many2one (hijo) | One2many (padre) | ondelete |
|---|---|---|
| `kebab.order.line.order_id` | `kebab.order.line_ids` | cascade |
| `kebab.order.partner_id` | `res.partner.kebab_order_ids` | restrict |
| `sale.order.kebab_order_id` | `kebab.order.sale_order_ids` | restrict |

<a id="s05"></a>
## S05 · Many2one con desplegable filtrado
```python
# Al mismo modelo, filtrado por tipo
    kebab_main_id = fields.Many2one(
        "product.template", string="Plato",
        domain=[("active", "=", True), ("sale_ok", "=", True), ("kebab_kind", "=", "main")],
    )
    kebab_side_id = fields.Many2one(
        "product.template", string="Acompañamiento",
        domain=[("active", "=", True), ("sale_ok", "=", True), ("kebab_kind", "=", "side")],
    )
    kebab_drink_id = fields.Many2one(
        "product.template", string="Bebida",
        domain=[("active", "=", True), ("sale_ok", "=", True), ("kebab_kind", "=", "drink")],
    )
```
```python
# A la variante, filtrando por un campo de su plantilla (ruta con punto)
    product_id = fields.Many2one(
        "product.product", string="Producto", required=True, ondelete="restrict",
        domain=[("active", "=", True), ("sale_ok", "=", True),
                ("product_tmpl_id.kebab_kind", "in", ["main", "side", "drink", "menu"])],
    )
```
`product.template` = ficha · `product.product` = variante (la usa `sale.order.line`) · `product_id.product_tmpl_id` = de variante a ficha. El dominio solo filtra; validar con [S08](#s08).

<a id="s06"></a>
## S06 · Calculados
```python
# Mismo registro
    @api.depends("quantity", "unit_price")
    def _compute_subtotal(self):
        for line in self:
            line.subtotal = line.quantity * line.unit_price
```
```python
# Suma de las líneas
    @api.depends("line_ids.subtotal")
    def _compute_amount_total(self):
        for order in self:
            order.amount_total = sum(order.line_ids.mapped("subtotal"))   # (A)
```
```python
# Con campos de los registros apuntados (cambiar Patatas recalcula los menús)
    kebab_savings = fields.Float(string="Ahorro", compute="_compute_kebab_savings", store=True)

    @api.depends("kebab_kind", "list_price", "kebab_main_id.list_price",
                 "kebab_side_id.list_price", "kebab_drink_id.list_price")
    def _compute_kebab_savings(self):
        for product in self:
            if (product.kebab_kind == "menu" and product.kebab_main_id
                    and product.kebab_side_id and product.kebab_drink_id):
                product.kebab_savings = (
                    product.kebab_main_id.list_price
                    + product.kebab_side_id.list_price
                    + product.kebab_drink_id.list_price
                    - product.list_price
                )
            else:
                product.kebab_savings = 0
```

<a id="s07"></a>
## S07 · Onchange
```python
# Proponer precio al elegir producto (luego editable)
    @api.onchange("product_id")
    def _onchange_product_id(self):
        self.unit_price = self.product_id.product_tmpl_id.list_price if self.product_id else 0
```
```python
# Limpiar Many2one si cambia el tipo
    @api.onchange("kebab_kind")
    def _onchange_kebab_kind(self):
        if self.kebab_kind != "menu":
            self.kebab_main_id = False
            self.kebab_side_id = False
            self.kebab_drink_id = False
```
No se ejecuta al cargar XML ni desde Python.

<a id="s08"></a>
## S08 · Constrains
```python
# Línea: cantidad, precio y producto válido
    @api.constrains("quantity", "unit_price", "product_id")
    def _check_line_values(self):
        for line in self:
            if line.quantity <= 0:
                raise ValidationError("La cantidad debe ser mayor que cero.")
            if line.unit_price < 0:
                raise ValidationError("El precio unitario no puede ser negativo.")
            product = line.product_id
            if (not product.active or not product.sale_ok
                    or product.product_tmpl_id.kebab_kind not in ("main", "side", "drink", "menu")):
                raise ValidationError("Selecciona un producto activo y vendible de Kebab Shop.")
```
```python
# Producto: precio no negativo y componentes del menú (tuplas + desempaquetado)
    @api.constrains("kebab_kind", "list_price", "kebab_main_id",
                    "kebab_side_id", "kebab_drink_id")
    def _check_kebab_product(self):
        for product in self:
            if product.kebab_kind and product.list_price < 0:
                raise ValidationError("El precio de un producto Kebab Shop no puede ser negativo.")
            if product.kebab_kind == "menu":
                components = [
                    (product.kebab_main_id, "main", "plato"),
                    (product.kebab_side_id, "side", "acompañamiento"),
                    (product.kebab_drink_id, "drink", "bebida"),
                ]
                for component, kind, label in components:
                    if not component:
                        raise ValidationError(f"El menú debe tener un {label}.")
                    if (component.kebab_kind != kind or not component.active
                            or not component.sale_ok):
                        raise ValidationError(f"Selecciona un {label} activo, vendible y del tipo correcto.")
```

<a id="s09"></a>
## S09 · Botones de estado
```python
    def action_start_preparation(self):
        for order in self:
            if order.state == "pending":
                if not order.line_ids:
                    raise UserError("Añade al menos un artículo antes de empezar la preparación.")
                order.state = "preparing"

    def action_mark_ready(self):
        for order in self:
            if order.state == "preparing":
                order.state = "ready"

    def action_deliver(self):
        for order in self:
            if order.state == "ready":
                order.state = "delivered"

    def action_cancel(self):
        for order in self:
            if order.state in ("pending", "preparing"):
                order.state = "cancelled"
```
Recorren `self` y saltan los que no cumplen → sirven para botón y acción múltiple.

<a id="s10"></a>
## S10 · Botón que crea presupuesto y lo abre (A)
```python
    sale_order_ids = fields.One2many("sale.order", "kebab_order_id",
                                     string="Presupuestos", copy=False)

    def action_create_quotation(self):
        self.ensure_one()
        if self.sale_order_ids:
            raise UserError("Este encargo ya tiene un presupuesto vinculado.")
        if self.state != "pending":
            raise UserError("Solo puedes crear presupuestos de encargos pendientes.")
        if not self.line_ids:
            raise UserError("Añade al menos un artículo para crear el presupuesto.")

        lines = []
        for line in self.line_ids:
            lines.append((0, 0, {                    # (0, 0, {...}) = crear línea
                "product_id": line.product_id.id,
                "product_uom_qty": line.quantity,
                "product_uom": line.product_id.uom_id.id,
                "price_unit": line.unit_price,
            }))
        quotation = self.env["sale.order"].create({
            "partner_id": self.partner_id.id,
            "user_id": self.env.user.id,
            "kebab_order_id": self.id,
            "order_line": lines,
        })
        return {
            "type": "ir.actions.act_window",
            "name": "Presupuesto",
            "res_model": "sale.order",
            "view_mode": "form",
            "res_id": quotation.id,
            "target": "current",
        }
```

<a id="s11"></a>
## S11 · Vínculo con Ventas + unique
```python
from odoo import fields, models


class SaleOrder(models.Model):
    _inherit = "sale.order"

    kebab_order_id = fields.Many2one(
        "kebab.order", string="Encargo Kebab Shop", ondelete="restrict", copy=False,
    )

    _sql_constraints = [                             # (A) (nombre, SQL, mensaje)
        ("kebab_order_unique", "unique(kebab_order_id)",
         "El encargo ya tiene un presupuesto vinculado."),
    ]
```

<a id="s12"></a>
## S12 · One2many en Contactos
```python
from odoo import fields, models


class ResPartner(models.Model):
    _inherit = "res.partner"

    kebab_order_ids = fields.One2many("kebab.order", "partner_id", string="Encargos Kebab Shop")
```

---

<a id="s13"></a>
## S13 · Lista con badge y colores
```xml
<record id="view_kebab_order_list" model="ir.ui.view">
    <field name="name">kebab.order.list</field>
    <field name="model">kebab.order</field>
    <field name="arch" type="xml">
        <list string="Encargos" default_order="pickup_at asc">
            <field name="name"/>
            <field name="partner_id"/>
            <field name="pickup_at"/>
            <field name="amount_total"/>
            <field name="state" widget="badge"
                   decoration-warning="state == 'preparing'"
                   decoration-success="state in ('ready', 'delivered')"
                   decoration-danger="state == 'cancelled'"/>
            <field name="create_uid"/>
        </list>
    </field>
</record>
```

<a id="s14"></a>
## S14 · Formulario con header y statusbar
```xml
<record id="view_kebab_order_form" model="ir.ui.view">
    <field name="name">kebab.order.form</field>
    <field name="model">kebab.order</field>
    <field name="arch" type="xml">
        <form string="Encargo">
            <header>
                <button name="action_start_preparation" type="object" string="Empezar preparación"
                        class="oe_highlight" invisible="state != 'pending'"/>
                <button name="action_mark_ready" type="object" string="Marcar como listo"
                        class="oe_highlight" invisible="state != 'preparing'"/>
                <button name="action_deliver" type="object" string="Entregar"
                        class="oe_highlight" invisible="state != 'ready'"/>
                <button name="action_cancel" type="object" string="Cancelar"
                        invisible="state not in ('pending', 'preparing')"/>
                <button name="action_create_quotation" type="object" string="Crear presupuesto"
                        invisible="state != 'pending' or sale_order_ids or not line_ids"/>
                <field name="state" widget="statusbar" readonly="1"
                       statusbar_visible="pending,preparing,ready,delivered,cancelled"/>
            </header>
            <sheet>
                <group>
                    <group>
                        <field name="name"/>
                        <field name="partner_id" readonly="state != 'pending'"/>
                    </group>
                    <group>
                        <field name="pickup_at" readonly="state != 'pending'"/>
                        <field name="create_uid" readonly="1"/>
                    </group>
                </group>
                <notebook>
                    <!-- S15 Artículos · Observaciones · S16 Ventas -->
                </notebook>
            </sheet>
        </form>
    </field>
</record>
```

<a id="s15"></a>
## S15 · Líneas editables + total abajo
```xml
<page string="Artículos" name="articles">
    <field name="line_ids" readonly="state != 'pending'">
        <list editable="bottom">
            <field name="product_id"/>
            <field name="quantity"/>
            <field name="unit_price"/>
            <field name="subtotal" readonly="1"/>
        </list>
    </field>
    <group class="oe_subtotal_footer">
        <field name="amount_total" readonly="1"/>
    </group>
</page>
<page string="Observaciones" name="notes">
    <field name="notes" nolabel="1"/>
</page>
```

<a id="s16"></a>
## S16 · One2many solo consulta
```xml
<page string="Ventas" name="sales">
    <field name="sale_order_ids" readonly="1">
        <list create="0" edit="0" delete="0">
            <field name="name"/>
            <field name="date_order"/>
            <field name="state"/>
            <field name="amount_total"/>
        </list>
    </field>
</page>
```

<a id="s17"></a>
## S17 · Búsqueda
```xml
<record id="view_kebab_order_search" model="ir.ui.view">
    <field name="name">kebab.order.search</field>
    <field name="model">kebab.order</field>
    <field name="arch" type="xml">
        <search string="Buscar encargos">
            <field name="name"/>
            <field name="partner_id"/>
            <field name="create_uid"/>
            <filter name="pending" string="Pendientes" domain="[('state', '=', 'pending')]"/>
            <filter name="preparing" string="En preparación" domain="[('state', '=', 'preparing')]"/>
            <filter name="ready" string="Listos" domain="[('state', '=', 'ready')]"/>
            <filter name="delivered" string="Entregados" domain="[('state', '=', 'delivered')]"/>
            <filter name="cancelled" string="Cancelados" domain="[('state', '=', 'cancelled')]"/>
            <separator/>
            <filter name="my_orders" string="Mis encargos" domain="[('create_uid', '=', uid)]"/>
            <group expand="0" string="Agrupar por">
                <filter name="group_state" string="Estado" context="{'group_by': 'state'}"/>
                <filter name="group_partner" string="Cliente" context="{'group_by': 'partner_id'}"/>
                <filter name="group_creator" string="Creador" context="{'group_by': 'create_uid'}"/>
            </group>
        </search>
    </field>
</record>
```
Búsqueda sobre modelo estándar (carta): añadir `<field name="priority" eval="99"/>`.
```xml
<filter name="main" string="Platos" domain="[('kebab_kind', '=', 'main')]"/>
<separator/>
<filter name="archived" string="Archivados" domain="[('active', '=', False)]"/>
<group expand="0" string="Agrupar por">
    <filter name="group_kind" string="Tipo" context="{'group_by': 'kebab_kind'}"/>
</group>
```

<a id="s18"></a>
## S18 · Acción de ventana
```xml
<record id="action_kebab_orders" model="ir.actions.act_window">
    <field name="name">Encargos</field>
    <field name="res_model">kebab.order</field>
    <field name="view_mode">list,form</field>
    <field name="search_view_id" ref="view_kebab_order_search"/>
</record>
```

<a id="s19"></a>
## S19 · Acción de servidor (varios registros)
```xml
<record id="action_kebab_mark_ready" model="ir.actions.server">
    <field name="name">Marcar como listos</field>
    <field name="model_id" ref="model_kebab_order"/>
    <field name="binding_model_id" ref="model_kebab_order"/>
    <field name="binding_view_types">list</field>
    <field name="state">code</field>
    <field name="code">records.action_mark_ready()</field>
</record>
```

---

<a id="s20"></a>
## S20 · Pestaña en formulario estándar + bloque condicional
```xml
<record id="view_product_template_form_kebab" model="ir.ui.view">
    <field name="name">product.template.form.kebab</field>
    <field name="model">product.template</field>
    <field name="inherit_id" ref="product.product_template_only_form_view"/>
    <field name="priority" eval="90"/>
    <field name="arch" type="xml">
        <xpath expr="//sheet/notebook" position="inside">
            <page string="Kebab Shop" name="kebab_shop" groups="kebab_shop.group_kebab_employee">
                <group>
                    <field name="kebab_kind"/>
                </group>
                <group string="Composición del menú" invisible="kebab_kind != 'menu'">
                    <field name="kebab_main_id" required="kebab_kind == 'menu'"/>
                    <field name="kebab_side_id" required="kebab_kind == 'menu'"/>
                    <field name="kebab_drink_id" required="kebab_kind == 'menu'"/>
                    <field name="kebab_savings" readonly="1"/>
                </group>
            </page>
        </xpath>
    </field>
</record>
```

<a id="s21"></a>
## S21 · Lista propia sobre modelo estándar
```xml
<record id="view_kebab_product_list" model="ir.ui.view">
    <field name="name">product.template.kebab.products.list</field>
    <field name="model">product.template</field>
    <field name="priority" eval="99"/>               <!-- no sustituye la estándar -->
    <field name="arch" type="xml">
        <list string="Productos de la carta">
            <field name="name"/>
            <field name="kebab_kind"/>
            <field name="list_price"/>
        </list>
    </field>
</record>

<record id="view_kebab_menu_list" model="ir.ui.view">
    <field name="name">product.template.kebab.menus.list</field>
    <field name="model">product.template</field>
    <field name="priority" eval="99"/>
    <field name="arch" type="xml">
        <list string="Menús">
            <field name="name"/>
            <field name="list_price"/>
            <field name="kebab_savings"/>
        </list>
    </field>
</record>
```

<a id="s22"></a>
## S22 · Acción con filtro, valor por defecto y vistas concretas
```xml
<record id="action_kebab_menus" model="ir.actions.act_window">
    <field name="name">Menús</field>
    <field name="res_model">product.template</field>
    <field name="view_mode">list,form</field>
    <field name="domain">[('kebab_kind', '=', 'menu')]</field>
    <field name="context">{'default_kebab_kind': 'menu', 'default_sale_ok': True}</field>
    <field name="search_view_id" ref="view_kebab_product_search"/>
</record>

<!-- (A) vista concreta por modo -->
<record id="action_kebab_menus_list" model="ir.actions.act_window.view">
    <field name="sequence" eval="1"/>
    <field name="view_mode">list</field>
    <field name="view_id" ref="view_kebab_menu_list"/>
    <field name="act_window_id" ref="action_kebab_menus"/>
</record>
<record id="action_kebab_menus_form" model="ir.actions.act_window.view">
    <field name="sequence" eval="2"/>
    <field name="view_mode">form</field>
    <field name="view_id" ref="product.product_template_only_form_view"/>
    <field name="act_window_id" ref="action_kebab_menus"/>
</record>
```
Productos: igual con `domain` `[('kebab_kind', 'in', ['main', 'side', 'drink'])]`, `default_kebab_kind: 'main'` y `view_kebab_product_list`.

<a id="s23"></a>
## S23 · Pestaña en Contactos
```xml
<record id="view_res_partner_form_kebab" model="ir.ui.view">
    <field name="name">res.partner.form.kebab</field>
    <field name="model">res.partner</field>
    <field name="inherit_id" ref="base.view_partner_form"/>
    <field name="arch" type="xml">
        <xpath expr="//sheet/notebook" position="inside">
            <page string="Kebab Shop" name="kebab_shop" groups="kebab_shop.group_kebab_employee">
                <field name="kebab_order_ids" readonly="1">
                    <list create="0" edit="0" delete="0">
                        <field name="name"/>
                        <field name="pickup_at"/>
                        <field name="state"/>
                        <field name="amount_total"/>
                    </list>
                </field>
            </page>
        </xpath>
    </field>
</record>
```

<a id="s24"></a>
## S24 · Campo detrás de otro en Ventas
```xml
<record id="view_sale_order_form_kebab" model="ir.ui.view">
    <field name="name">sale.order.form.kebab</field>
    <field name="model">sale.order</field>
    <field name="inherit_id" ref="sale.view_order_form"/>
    <field name="arch" type="xml">
        <xpath expr="//sheet//field[@name='partner_id']" position="after">
            <field name="kebab_order_id" readonly="1" invisible="not kebab_order_id"
                   groups="kebab_shop.group_kebab_employee"/>
        </xpath>
    </field>
</record>
```

<a id="s25"></a>
## S25 · Menús
```xml
<menuitem id="menu_kebab_root" name="Kebab Shop" sequence="30"
          groups="kebab_shop.group_kebab_employee,kebab_shop.group_kebab_manager"/>
<menuitem id="menu_kebab_catalog" name="Carta" parent="menu_kebab_root" sequence="10"/>
<menuitem id="menu_kebab_products" name="Productos" parent="menu_kebab_catalog"
          action="action_kebab_products" sequence="10"/>
<menuitem id="menu_kebab_menus" name="Menús" parent="menu_kebab_catalog"
          action="action_kebab_menus" sequence="20"/>
<menuitem id="menu_kebab_orders" name="Encargos" parent="menu_kebab_root"
          action="action_kebab_orders" sequence="20"/>
```

---

<a id="s26"></a>
## S26 · Grupos
```xml
<record id="group_kebab_employee" model="res.groups">
    <field name="name">Empleado Kebab</field>
    <field name="implied_ids" eval="[(4, ref('base.group_user')), (4, ref('sales_team.group_sale_salesman'))]"/>
</record>

<record id="group_kebab_manager" model="res.groups">
    <field name="name">Responsable Kebab</field>
    <field name="implied_ids" eval="[(4, ref('group_kebab_employee')), (4, ref('sales_team.group_sale_salesman_all_leads')), (4, ref('product.group_product_manager'))]"/>
    <field name="users" eval="[(4, ref('base.user_admin'))]"/>
</record>
```

<a id="s27"></a>
## S27 · Reglas de registro
```xml
<!-- Empleado: solo propios -->
<record id="rule_order_employee" model="ir.rule">
    <field name="name">Empleado: encargos propios</field>
    <field name="model_id" ref="model_kebab_order"/>
    <field name="groups" eval="[(4, ref('group_kebab_employee'))]"/>
    <field name="domain_force">[('create_uid', '=', user.id)]</field>
    <field name="perm_read" eval="True"/>
    <field name="perm_write" eval="True"/>
    <field name="perm_create" eval="True"/>
    <field name="perm_unlink" eval="True"/>
</record>

<!-- Empleado: líneas por el creador del encargo -->
<record id="rule_line_employee" model="ir.rule">
    <field name="name">Empleado: líneas de encargos propios</field>
    <field name="model_id" ref="model_kebab_order_line"/>
    <field name="groups" eval="[(4, ref('group_kebab_employee'))]"/>
    <field name="domain_force">[('order_id.create_uid', '=', user.id)]</field>
    <field name="perm_read" eval="True"/>
    <field name="perm_write" eval="True"/>
    <field name="perm_create" eval="True"/>
    <field name="perm_unlink" eval="True"/>
</record>

<!-- Responsable: todos (OR con la de empleado) -->
<record id="rule_order_manager" model="ir.rule">
    <field name="name">Responsable: todos los encargos</field>
    <field name="model_id" ref="model_kebab_order"/>
    <field name="groups" eval="[(4, ref('group_kebab_manager'))]"/>
    <field name="domain_force">[(1, '=', 1)]</field>
</record>

<record id="rule_line_manager" model="ir.rule">
    <field name="name">Responsable: todas las líneas</field>
    <field name="model_id" ref="model_kebab_order_line"/>
    <field name="groups" eval="[(4, ref('group_kebab_manager'))]"/>
    <field name="domain_force">[(1, '=', 1)]</field>
</record>
```
`perm_*` = cuándo se aplica la regla (no da permisos). Reglas de grupo → OR. Regla sin `groups` (global) → AND para todos.

<a id="s28"></a>
## S28 · CSV
```csv
id,name,model_id/id,group_id/id,perm_read,perm_write,perm_create,perm_unlink
access_order_employee,kebab.order.employee,model_kebab_order,kebab_shop.group_kebab_employee,1,1,1,0
access_order_manager,kebab.order.manager,model_kebab_order,kebab_shop.group_kebab_manager,1,1,1,1
access_line_employee,kebab.order.line.employee,model_kebab_order_line,kebab_shop.group_kebab_employee,1,1,1,1
access_line_manager,kebab.order.line.manager,model_kebab_order_line,kebab_shop.group_kebab_manager,1,1,1,1
```
Orden: **read, write, create, unlink**. Modelos heredados: sin línea.

---

<a id="s29"></a>
## S29 · Data
```xml
<odoo noupdate="1">
    <record id="product_kebab" model="product.template">
        <field name="name">Kebab clásico</field>
        <field name="kebab_kind">main</field>
        <field name="list_price">5.5</field>
        <field name="sale_ok" eval="True"/>
        <field name="active" eval="True"/>
    </record>
    <!-- product_durum 6.5 main · product_fries 2.0 side · product_drink 1.5 drink -->

    <!-- Menú después de sus componentes; kebab_savings no se escribe -->
    <record id="product_menu_kebab" model="product.template">
        <field name="name">Menú Kebab</field>
        <field name="kebab_kind">menu</field>
        <field name="list_price">8.0</field>
        <field name="sale_ok" eval="True"/>
        <field name="active" eval="True"/>
        <field name="kebab_main_id" ref="product_kebab"/>
        <field name="kebab_side_id" ref="product_fries"/>
        <field name="kebab_drink_id" ref="product_drink"/>
    </record>
</odoo>
```

<a id="s30"></a>
## S30 · Demo
```xml
<odoo noupdate="1">
    <record id="demo_partner" model="res.partner">
        <field name="name">Cliente de ejemplo Kebab</field>
    </record>

    <record id="demo_order_pending" model="kebab.order">
        <field name="name">ENC-DEMO-001</field>
        <field name="partner_id" ref="demo_partner"/>
        <field name="pickup_at" eval="(datetime.now() + timedelta(hours=2)).strftime('%Y-%m-%d %H:%M:%S')"/>
        <field name="state">pending</field>
    </record>

    <!-- search: la línea pide product.product; data creó product.template -->
    <record id="demo_line_pending_1" model="kebab.order.line">
        <field name="order_id" ref="demo_order_pending"/>
        <field name="product_id" search="[('product_tmpl_id', '=', ref('product_menu_kebab'))]"/>
        <field name="quantity" eval="2"/>
        <field name="unit_price" eval="8.0"/>       <!-- onchange no corre en XML -->
    </record>
</odoo>
```

---

<a id="s31"></a>
## S31 · Chuleta

| Atributo de vista | Ejemplo |
|---|---|
| Ocultar | `invisible="state != 'pending'"` · `invisible="not kebab_order_id"` |
| Varias condiciones | `invisible="state != 'pending' or sale_order_ids or not line_ids"` |
| Solo lectura | `readonly="1"` · `readonly="state != 'pending'"` |
| Obligatorio si | `required="kebab_kind == 'menu'"` |
| Solo un grupo | `groups="kebab_shop.group_kebab_employee"` |
| Tabla solo consulta | `<list create="0" edit="0" delete="0">` |

| XPath | Posición |
|---|---|
| `//sheet/notebook` | `inside` → pestaña al final |
| `//sheet//field[@name='partner_id']` | `after` → detrás del campo |

| En la acción | Efecto |
|---|---|
| `domain` | Filtro fijo |
| `context` `default_<campo>` | Valor al crear |
| `search_view_id` | Búsqueda concreta |

| XML de datos | Sintaxis |
|---|---|
| Booleano | `eval="True"` |
| Many2one | `ref="xml_id"` |
| Many2one por búsqueda | `search="[('product_tmpl_id', '=', ref('xml_id'))]"` |
| No sobrescribir con `-u` | `<odoo noupdate="1">` |

| XML ID estándar | Qué |
|---|---|
| `product.product_template_only_form_view` | Form de producto |
| `base.view_partner_form` | Form de contacto |
| `sale.view_order_form` | Form de presupuesto |
| `base.group_user` | Usuario interno |
| `sales_team.group_sale_salesman` | Ventas: mis documentos |
| `sales_team.group_sale_salesman_all_leads` | Ventas: todos |
| `product.group_product_manager` | Gestión de productos |
| `base.user_admin` | Administrador |

| Excepción | Dónde |
|---|---|
| `UserError` | Métodos de botón |
| `ValidationError` | `@api.constrains` |

**Actualizar:**
```bash
docker compose stop web
docker compose run --rm web odoo -d aulatec -u kebab_shop --stop-after-init --no-http
docker compose start web
```
