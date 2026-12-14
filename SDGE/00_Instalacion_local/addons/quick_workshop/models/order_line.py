from odoo import api, fields, models
from odoo.exceptions import ValidationError


class Workshop_order_line(models.Model):
    _name = "workshop.order.line"
    _description = "Línea de la orden del taller"
    name = fields.Char(string="Nombre")
    order_id = fields.Many2one(
        "workshop.order", string="id Orden", ondelete="cascade")
    product_id = fields.Many2one("product.product", string="id del producto", required=True, domain=[(
        "active", "=", True), ("sale_ok", "=", True), ("product_tmpl_id.is_workshop_item", "=", True)])
    # No puede ser negativo
    quantity = fields.Float(string="cantidad", default=1.0, required=True)
    # No puede ser negativo
    unit_price = fields.Float(string="Precio unitario", required=True)

    # Campos calculados
    line_hours = fields.Float(
        string="Horas de la línea", compute="_compute_line_hours")
    subtotal = fields.Float(string="Subtotal", compute="_compute_subtotal")

    @api.depends("quantity", "product_id.estimated_hours")
    def _compute_line_hours(self):
        for line in self:
            line.line_hours = line.quantity * line.product_id.estimated_hours

    @api.depends("quantity", "unit_price")
    def _compute_subtotal(self):
        for line in self:
            line.subtotal = line.quantity * line.unit_price

    @api.onchange("product_id", "list_price", "product_id.list_price", "unit_price")
    def _onchange_product_id(self):
        for line in self:
            if line.product_id:
                line.unit_price = line.list_price

    @api.constrains("product_id", "unit_price")
    def _check_lines(self):
        for line in self:
            if line.quantity <= 0:
                raise ValidationError("La cantidad debe ser mayor a 0")
            if line.unit_price < 0:
                raise ValidationError(
                    "El precio unitario no debe ser menor a 0")
            if line.product_id and not line.product_id.product_tmpl_id.is_workshop_item:
                raise ValidationError(
                    "El producto seleccionado no pertenece al taller")
