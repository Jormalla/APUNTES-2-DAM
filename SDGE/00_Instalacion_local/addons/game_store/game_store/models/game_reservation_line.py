# LÍNEA DE RESERVA: un producto, una cantidad y un precio guardado.
# Equivale a kebab.order.line. Un pack se guarda como un único producto.

from odoo import api, fields, models
from odoo.exceptions import ValidationError


class GameReservationLine(models.Model):
    _name = "game.reservation.line"
    _description = "Línea de reserva Game Store"

    # cascade: al borrar la reserva se borran sus líneas.
    reservation_id = fields.Many2one(
        "game.reservation", string="Reserva", required=True, ondelete="cascade",
    )
    # product.product es la variante que usa sale.order.line. La ruta con punto
    # filtra por el tipo que añadimos a la plantilla (product_tmpl_id).
    product_id = fields.Many2one(
        "product.product", string="Producto", required=True, ondelete="restrict",
        domain=[("active", "=", True), ("sale_ok", "=", True),
                ("product_tmpl_id.game_kind", "in", ["game", "console", "accessory", "bundle"])],
    )
    quantity = fields.Integer(string="Cantidad", required=True, default=1)
    # Float normal: conserva el precio aunque luego cambie el catálogo.
    unit_price = fields.Float(string="Precio unitario")
    subtotal = fields.Float(string="Subtotal", compute="_compute_subtotal", store=True)

    @api.depends("quantity", "unit_price")
    def _compute_subtotal(self):
        for line in self:
            line.subtotal = line.quantity * line.unit_price

    # Propone el precio de catálogo al elegir producto; después se puede editar.
    # No se ejecuta al cargar XML: en la demo el precio se escribe a mano.
    @api.onchange("product_id")
    def _onchange_product_id(self):
        self.unit_price = self.product_id.product_tmpl_id.list_price if self.product_id else 0

    @api.constrains("quantity", "unit_price", "product_id")
    def _check_line_values(self):
        for line in self:
            if line.quantity <= 0:
                raise ValidationError("La cantidad debe ser mayor que cero.")
            if line.unit_price < 0:
                raise ValidationError("El precio unitario no puede ser negativo.")
            product = line.product_id
            if (not product.active or not product.sale_ok
                    or product.product_tmpl_id.game_kind not in ("game", "console", "accessory", "bundle")):
                raise ValidationError("Selecciona un producto activo y vendible de Game Store.")
