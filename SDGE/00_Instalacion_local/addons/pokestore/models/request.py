from odoo import api, fields, models
from odoo.exceptions import ValidationError

class PokeStoreRequest(models.Model):
    _name = "pokestore.request"
    _description="Solicitudes de pokestore"
    _order="request_date, id desc"

    name = fields.Char(string="Nombre", required=True)
    active = fields.Boolean(string='Activo', default=True)

    partner_id = fields.Many2one(
        "res.partner",
        string="Cliente que solicita la figura",
        ondelete="restrict",
        required=True
    )

    figure_id = fields.Many2one(
        "pokestore.figure",
        string="Figura solicitada",
        ondelete="restrict",
        required=True
    )

    channel_id = fields.Many2one(
        "pokestore.request.channel",
        string="Canal",
        ondelete="restrict",
        required=True
    )

    responsible_id = fields.Many2one(
        "res.users",
        string="Responsable",
        default=lambda self: self.env.user,
        domain="[('share', '=', 'False')]",
        ondelete = "restrict"
    )

    request_date = fields.Date(
        string='Fecha de solicitud',
        required=True,
        default=fields.Date.context_today
    )

    tag_ids = fields.Many2many(
        "pokestore.tag",
        string="Etiquetas"
    )

    quantity = fields.Integer(
        String="Cantidad",
        default=1,
        required=True
    )

    unit_price = fields.Float(
        String="Precio unitario estimado",
        required = True
    )

    estimated_total = fields.Float(
        String="Total estimado",
        compute='_compute_estimated_total',
        store=True
    )

    state = fields.Selection(
        [
            ("pending", "Pendiente"),
            ("attended", "Atendida"),
            ("cancelled", "Cancelada")
        ],
        string="Estado",
        default="pending",
        required=True
    )

    notes = fields.Text(
        string="Observaciones de la solicitud"
    )

    # ======== MÉTODO PARA CAMPO CALCULADO =======
    @api.depends("quantity", "unit_price")
    def _compute_estimated_total(self):
        for request in self:
            request.estimated_total = request.quantity * request.unit_price

    # ======== COMPROBACIONES DE ERROR ==========
    @api.constrains("unit_price")
    def _check_rules_request(self):
        for request in self:
            if request.unit_price < 0:
                raise ValidationError("El precio estimado no debe ser negativo.")
            if request.quantity <= 0:
                raise ValidationError("La cantidad debe ser mayor a 0.")

    # ======== ONCHANGE ========
    @api.onchange('figure_id')
    def _onchange_figure_id(self):
        if self.figure_id:
            self.unit_price = self.figure_id.price
        else:
            self.unit_price = 0.0

    # ======== MÉTODOS ========
    def action_attend(self):
        for request in self:
            if request.state == "pending":
                request.state = "attended"

    def action_cancel(self):
        for request in self:
            if request.state == "pending":
                request.state = "cancelled"