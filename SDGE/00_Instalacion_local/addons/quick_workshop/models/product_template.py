from odoo import api, fields, models
from odoo.exceptions import ValidationError
class Workshop_product(models.Model):
    _inherit = "product.template"

    SELECTION_WORKSHOP_KIND = [
                ("labor", "Mano de obra"),
                ("part", "Recambio")
            ]
    
    is_workshop_item = fields.Boolean(string="Es un item del taller", default=False)
    workshop_kind = fields.Selection(SELECTION_WORKSHOP_KIND, string="Tipo de trabajo")
    estimated_hours = fields.Float(string="Horas estimadas", default=0.0)

    # REGLAS
    @api.constrains("is_workshop_item", "workshop_kind", "estimated_hours", "list_price")
    def _check_product_rules(self):
        for product in self:
            if product.is_workshop_item and not product.workshop_kind:
                raise ValidationError("Debes indicar el tipo de trabajo si seleccionas item")
            if product.is_workshop_item and product.list_price:
                raise ValidationError("Los item de taller no deben tener precio de venta")
            if product.is_workshop_item and product.estimated_hours < 0.0:
                raise ValidationError("Las horas estimadas no deben ser negativas")


    # ONCHANGE
    @api.onchange("is_workshop_item", "workshop_kind", "estimated_hours")
    def _onchange_estimated_hours(self):
        for product in self:
            if not product.is_workshop_item:
                product.workshop_kind = None
                product.estimated_hours = 0.0