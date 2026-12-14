from odoo import api, fields, models


class Workshop_order(models.Model):
    ESTADOS = [("draft", "borrador"), ("in_progress", "En taller"),
               ("done", "Finalizado"), ("cancelled", "Cancelado")]
    _name = "workshop.order"
    _description = "Orden del taller"
    name = fields.Char(string="Nombre", default="Nuevo", readonly=True)
    partner_id = fields.Many2one(
        "res.partner",
        string="Propietario del vehículo",
        required=True,
        ondelete="restrict"
    )
    license_plate = fields.Char(String="Matrícula de vehículo")
    entry_date = fields.Datetime(
        String="Fecha de entrada", default=fields.Datetime.now)
    state = fields.Selection(
        ESTADOS, String="Estado del servicio", default="draft")
    line_ids = fields.One2many(
        "workshop.order.line", "order_id", String="Líneas")
    total_hours = fields.Float(
        String="Horas totales", compute="_compute_total_hours", store=True)
    amount_total = fields.Float(
        String="Total dinero de las líneas", compute="_compute_amount_total", store=True)
    sale_order_id = fields.Many2one(
        "sale.order", readonly=True, copy=False, String="Venta del servicio")

    @api.depends("line_ids.line_hours")
    def _compute_total_hours(self):
        for order in self:
            order.total_hours = sum(order.line_ids.mapped("line_hours"))

    @api.depends("line_ids.subtotal")
    def _compute_amount_total(self):
        for order in self:
            order.amount_total = sum(order.line_ids.mapped("subtotal"))
