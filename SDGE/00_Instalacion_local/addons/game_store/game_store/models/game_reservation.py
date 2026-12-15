# RESERVAS: modelo propio con estados de tienda y conexión con Ventas.
# Equivale a kebab.order. Los métodos de estado recorren self (uno o varios registros).

from odoo import api, fields, models
from odoo.exceptions import UserError


class GameReservation(models.Model):
    _name = "game.reservation"
    _description = "Reserva Game Store"
    # Orden por fecha de recogida ascendente; id resuelve los empates.
    _order = "pickup_date asc, id asc"

    name = fields.Char(string="Referencia", required=True)
    # restrict: no se puede borrar un contacto que tiene reservas.
    partner_id = fields.Many2one(
        "res.partner", string="Cliente", required=True, ondelete="restrict",
    )
    pickup_date = fields.Datetime(string="Recogida", required=True)
    state = fields.Selection([
        ("pending", "Pendiente"),
        ("preparing", "En preparación"),
        ("ready", "Lista para recoger"),
        ("delivered", "Entregada"),
        ("cancelled", "Cancelada"),
    ], string="Estado", required=True, default="pending")
    # One2many inverso de reservation_id de las líneas.
    line_ids = fields.One2many("game.reservation.line", "reservation_id", string="Artículos")
    amount_total = fields.Float(
        string="Total sin impuestos", compute="_compute_amount_total", store=True,
    )
    notes = fields.Text(string="Observaciones")
    # One2many inverso del Many2one game_reservation_id añadido a sale.order.
    # AMPLIACIÓN: copy=False evita copiar el vínculo al duplicar la reserva.
    sale_order_ids = fields.One2many(
        "sale.order", "game_reservation_id", string="Presupuestos", copy=False,
    )

    # Al añadir/quitar líneas o cambiar un subtotal se recalcula el total.
    @api.depends("line_ids.subtotal")
    def _compute_amount_total(self):
        for reservation in self:
            # AMPLIACIÓN: mapped devuelve la lista de subtotales; sum los suma (vacía = 0).
            reservation.amount_total = sum(reservation.line_ids.mapped("subtotal"))

    # ===== BOTONES DE ESTADO =====
    # De Pendiente a En preparación. Sin artículos no se permite.
    def action_start_preparation(self):
        for reservation in self:
            if reservation.state == "pending":
                if not reservation.line_ids:
                    raise UserError("Añade al menos un artículo antes de empezar la preparación.")
                reservation.state = "preparing"

    # De En preparación a Lista. Lo reutiliza también la acción de servidor.
    def action_mark_ready(self):
        for reservation in self:
            if reservation.state == "preparing":
                reservation.state = "ready"

    # De Lista a Entregada.
    def action_deliver(self):
        for reservation in self:
            if reservation.state == "ready":
                reservation.state = "delivered"

    # Cancelar solo desde Pendiente o En preparación. No toca presupuestos.
    def action_cancel(self):
        for reservation in self:
            if reservation.state in ("pending", "preparing"):
                reservation.state = "cancelled"

    # ===== BOTÓN QUE CREA UN PRESUPUESTO Y LO ABRE =====
    # AMPLIACIÓN: crear un registro de otro modelo con el ORM y devolver una acción.
    def action_create_quotation(self):
        # AMPLIACIÓN: ensure_one exige exactamente un registro (botón de formulario).
        self.ensure_one()
        if self.sale_order_ids:
            raise UserError("Esta reserva ya tiene un presupuesto vinculado.")
        if self.state != "pending":
            raise UserError("Solo puedes crear presupuestos de reservas pendientes.")
        if not self.line_ids:
            raise UserError("Añade al menos un artículo para crear el presupuesto.")

        # AMPLIACIÓN: (0, 0, {valores}) crea una línea nueva dentro del One2many.
        lines = []
        for line in self.line_ids:
            lines.append((0, 0, {
                "product_id": line.product_id.id,
                "product_uom_qty": line.quantity,
                "product_uom": line.product_id.uom_id.id,
                "price_unit": line.unit_price,
            }))
        # Sin sudo(): se usan los permisos del usuario conectado.
        quotation = self.env["sale.order"].create({
            "partner_id": self.partner_id.id,
            "user_id": self.env.user.id,
            "game_reservation_id": self.id,
            "order_line": lines,
        })
        # El botón devuelve una acción de ventana que abre el presupuesto creado.
        return {
            "type": "ir.actions.act_window",
            "name": "Presupuesto",
            "res_model": "sale.order",
            "view_mode": "form",
            "res_id": quotation.id,
            "target": "current",
        }
