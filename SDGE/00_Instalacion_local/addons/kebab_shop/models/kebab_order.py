# ENCARGOS: modelo propio con estados de cocina y conexión con Ventas.
# Los métodos de estado trabajan con recordsets, como las acciones de PokeStore.
# La creación del presupuesto es una ampliación del uso del ORM y se explica abajo.

from odoo import api, fields, models
from odoo.exceptions import UserError


class KebabOrder(models.Model):
    _name = "kebab.order"
    _description = "Encargo Kebab Shop"
    # Orden por fecha de recogida ascendente. id resuelve los empates.
    _order = "pickup_at asc, id asc"

    name = fields.Char(string="Referencia", required=True)
    # Many2one a Contactos; restrict protege la referencia mientras haya un encargo.
    partner_id = fields.Many2one(
        "res.partner", string="Cliente", required=True, ondelete="restrict",
    )
    pickup_at = fields.Datetime(string="Recogida", required=True)
    # Los valores técnicos de Selection son los usados en Python, dominios y XML.
    # El estado inicial es pending. Los métodos controlan las transiciones válidas.
    state = fields.Selection([
        ("pending", "Pendiente"),
        ("preparing", "En preparación"),
        ("ready", "Listo"),
        ("delivered", "Entregado"),
        ("cancelled", "Cancelado"),
    ], string="Estado", required=True, default="pending")
    # One2many inverso de order_id. No guarda una lista duplicada de IDs en
    # el encargo: Odoo obtiene las líneas cuyo order_id apunta a este registro.
    line_ids = fields.One2many("kebab.order.line", "order_id", string="Artículos")
    # Se almacena en la base y se recalcula al cambiar las dependencias.
    amount_total = fields.Float(string="Total sin impuestos", compute="_compute_amount_total", store=True)
    notes = fields.Text(string="Observaciones")
    # One2many inverso del Many2one kebab_order_id que añadimos a sale.order.
    # Permite saber si existe presupuesto y consultarlo sin copiar sus datos.
    # AMPLIACIÓN: copy=False evita copiar este vínculo al duplicar el encargo.
    sale_order_ids = fields.One2many("sale.order", "kebab_order_id", string="Presupuestos", copy=False)

    # Dependencia a través del One2many: al añadir/quitar líneas o cambiar
    # subtotal, se recalcula el total del encargo.
    @api.depends("line_ids.subtotal")
    def _compute_amount_total(self):
        for order in self:
            # AMPLIACIÓN: mapped("subtotal") obtiene los valores del campo subtotal
            # de todas las líneas. sum() (visto en Python) los suma; con lista vacía da 0.
            # Equivale a iniciar total=0 y sumar line.subtotal recorriendo order.line_ids.
            order.amount_total = sum(order.line_ids.mapped("subtotal"))

    # Método invocado por botón type="object". self puede contener varios
    # encargos: no se supone que sea un único registro.
    def action_start_preparation(self):
        for order in self:
            if order.state == "pending":
                # No hay artículos si el One2many está vacío.
                # AMPLIACIÓN: UserError muestra un mensaje de negocio al ejecutar una acción.
                # ValidationError se usa aquí en las restricciones de datos. Una excepción
                # interrumpe la operación; la transacción se revierte si no se captura.
                if not order.line_ids:
                    raise UserError("Añade al menos un artículo antes de empezar la preparación.")
                order.state = "preparing"

    # Se reutiliza desde el botón y la acción de servidor de la lista.
    # Recorre todos los registros y solo modifica los que están en preparing.
    # No se necesita return True: el método modifica registros.
    def action_mark_ready(self):
        for order in self:
            if order.state == "preparing":
                order.state = "ready"

    # Solo un encargo Listo puede pasar a Entregado. Los demás se ignoran.
    def action_deliver(self):
        for order in self:
            if order.state == "ready":
                order.state = "delivered"

    # Cancelar solo desde pending/preparing. No toca presupuestos ni stock.
    def action_cancel(self):
        for order in self:
            if order.state in ("pending", "preparing"):
                order.state = "cancelled"

    # AMPLIACIÓN: crear un registro de otro modelo mediante el ORM y devolver
    # una acción de ventana desde Python. Se mantiene la seguridad del usuario
    # conectado. No se requiere conocer wizards, controladores ni APIs externas.
    def action_create_quotation(self):
        # AMPLIACIÓN: ensure_one() exige exactamente un registro en self. El botón
        # se ejecuta desde un formulario y solo abre un presupuesto. Si se invoca
        # con cero o varios encargos, Odoo lanza un error. No lo usamos en acciones
        # múltiples como action_mark_ready.
        self.ensure_one()
        # Si ya hay presupuesto, abortamos antes de crear otro. La restricción
        # SQL del modelo sale.order también impide duplicados simultáneos.
        if self.sale_order_ids:
            raise UserError("Este encargo ya tiene un presupuesto vinculado.")
        # Las condiciones también se comprueban en Python, no solo en invisible.
        if self.state != "pending":
            raise UserError("Solo puedes crear presupuestos de encargos pendientes.")
        if not self.line_ids:
            raise UserError("Añade al menos un artículo para crear el presupuesto.")

        # No se elevan permisos: se utiliza el usuario que ejecuta la acción.
        # AMPLIACIÓN: comandos relacionales ORM. (0, 0, diccionario) significa
        # crear una nueva línea One2many con esos valores; los dos ceros son
        # parte de la sintaxis de creación, no IDs de productos. Construimos una
        # lista de comandos, uno por artículo, y la pasamos a order_line.
        lines = []
        for line in self.line_ids:
            # Campos estándar de sale.order.line: product_id es la variante,
            # product_uom_qty la cantidad, product_uom la unidad de medida,
            # price_unit el precio de la línea original. En Many2one pasamos .id
            # (el identificador entero), no el recordset completo.
            lines.append((0, 0, {
                "product_id": line.product_id.id,
                "product_uom_qty": line.quantity,
                "product_uom": line.product_id.uom_id.id,
                "price_unit": line.unit_price,
            }))
        # AMPLIACIÓN: self.env["sale.order"] obtiene el modelo estándar de Ventas
        # con el entorno actual (base, usuario, contexto). create(diccionario)
        # crea un registro y devuelve su recordset. No usamos sudo(): Odoo
        # comprueba los permisos normales. env.user.id es el comercial actual.
        # Los comandos de order_line crean las líneas y las enlazan al presupuesto
        # a través de su Many2one inverso. Odoo calcula impuestos según su configuración.
        quotation = self.env["sale.order"].create({
            "partner_id": self.partner_id.id,
            "user_id": self.env.user.id,
            "kebab_order_id": self.id,
            "order_line": lines,
        })
        # AMPLIACIÓN: un botón puede devolver una acción de ventana en un dict.
        # res_model indica qué modelo abrir; res_id es el ID del presupuesto recién
        # creado; view_mode=form pide su formulario y target=current la ventana actual.
        # No se confirma el presupuesto ni se generan facturas.
        return {
            "type": "ir.actions.act_window",
            "name": "Presupuesto",
            "res_model": "sale.order",
            "view_mode": "form",
            "res_id": quotation.id,
            "target": "current",
        }
