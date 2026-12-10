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
            ("drink", "Bebida"),
            ("menu", "Menú")
        ],
        string="Categoría de producto"
    )

    # PLATO PRINCIPAL
    kebab_main_id = fields.Many2one(
        "product.template",
        string="Plato principal",
        ondelete="restrict",
        domain=[("kebab_kind", "=", "main"),
                ("active", "=", True),
                ("sale_ok", "=", True)],
    )

    # ACOMPAÑAMIENTO
    kebab_side_id = fields.Many2one(
        "product.template",
        string="Acompañamiento",
        ondelete="restrict",
        domain=[("kebab_kind", "=", "side"),
                ("active", "=", True),
                ("sale_ok", "=", True)],
    )

    # BEBIDAS
    kebab_drink_id = fields.Many2one(
        "product.template",
        string="Bebida",
        ondelete="restrict",
        domain=[("kebab_kind", "=", "drink"),
                ("active", "=", True),
                ("sale_ok", "=", True)],
    )

    # CAMPO CALCULADO
    kebab_savings = fields.Float(
        string="Ahorro del menú", digits=(16, 2), compute="_compute_kebab_savings", store=True, readonly=True)

    @api.depends(
        "kebab_kind", "list_price",
        "kebab_main_id.list_price",
        "kebab_side_id.list_price",
        "kebab_drink_id.list_price",
    )
    def _compute_kebab_savings(self):
        for product in self:
            if (product.kebab_kind == "menu" and product.kebab_main_id and product.kebab_side_id and product.kebab_drink_id):
                total = product.kebab_main_id.list_price + \
                    product.kebab_side_id.list_price + product.kebab_drink_id.list_price
                product.kebab_savings = total - product.list_price
            else:
                product.kebab_savings = 0.0

    # REGLAS
    @api.constrains("kebab_kind", "kebab_main_id", "kebab_side_id", "kebab_drink_id")
    def _check_rules(self):
        for product in self:
            if product.kebab_kind != "menu":
                continue
            if not (product.kebab_main_id
                    and product.kebab_side_id
                    and product.kebab_drink_id):
                raise ValidationError(
                    "El menú debe contener plato principal, acompañamiento y bebida.")
            if product.kebab_main_id.kebab_kind != "main":
                raise ValidationError(
                    "El plato principal debe ser de tipo Plato.")
            if product.kebab_side_id.kebab_kind != "side":
                raise ValidationError(
                    "El acompañamiento debe ser de tipo Acompañamiento.")
            if product.kebab_drink_id.kebab_kind != "drink":
                raise ValidationError("La bebida debe ser de tipo Bebida.")

    @api.constrains("kebab_kind", "list_price")
    def _check_kebab_price(self):
        for product in self:
            if product.kebab_kind and product.list_price < 0:
                raise ValidationError(
                    "Un producto de Kebab Shop no puede tener precio de venta negativo.")

    @api.onchange("kebab_kind")
    def _onchange_kebab_kind(self):
        for product in self:
            if product.kebab_kind != "menu":
                product.kebab_main_id = False
                product.kebab_side_id = False
                product.kebab_drink_id = False
