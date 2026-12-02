from odoo import api, fields, models
from odoo.exceptions import ValidationError
# Ampliación de product.template: catálogo y composición de menús.


class KebabShopProductTemplate(models.Model):
    _inherit = "product.template"

    # TIPO DE CONSUMO
    kebab_kind = fields.Selection(
        [
            ("main", "Plato"),
            ("side", "Acompañamiento"),
            ("drink ", "Bebida"),
            ("menu", "Menú")
        ],
        string="Categoría de producto",
        required=True
    )

    # PLATO PRINCIPAL
    kebab_main_id = fields.Many2one(
        "product.template",
        string="Plato principale",
        ondelete="restrict",
        domain=[("kebab_kind", "=", "main")]
    )

    # ACOMPAÑAMIENTO
    kebab_side_id = fields.Many2one(
        "product.template",
        string="Acompañamiento",
        ondelete="restrict",
        domain=[("kebab_kind", "=", "side")]
    )

    # BEBIDAS
    kebab_drink_id = fields.Many2one(
        "product.template",
        string="Bebidas",
        ondelete="restrict",
        domain=[("kebab_kind", "=", "drink")]
    )

    # CAMPO CALCULADO
    kebab_savings = fields.Float(
        string="Coste del menú", compute="_compute_kebab_savings", store=True, readonly=True)

    @api.depends("kebab_kind", "list_price", " kebab_main_id", "kebab_side_id", "kebab_drink_id")
    def _compute_kebab_savings(self):
        for product in self:
            if (product.kebab_kind == "menu" and product.kebab_main_id and product.kebab_side_id and product.kebab_drink_id):
                total = product.kebab_main_id.list_price + \
                    product.kebab_side_id.list_price + product.kebab_drink_id.list_price
                product.kebab_savings = total - product.list_price
            else:
                product.kebab_savings = total - 0.0

    # REGLAS
    @api.constrains("kebab_kind", "kebab_main_id", "kebab_side_id", "kebab_drink_id")
    def _check_rules(self):
        for product in self:
            if product.kebab_kind == "menu" and not product.kebab_main_id and not product.kebab_side_id and not product.kebab_drink_id:
                raise ValidationError(
                    "El menú debe contener plato principal, acompañamiento y bebida")
