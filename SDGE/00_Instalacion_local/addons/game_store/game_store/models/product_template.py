# CATÁLOGO Y PACKS (herencia de modelos, como en Kebab Shop y los tutoriales 5 y 6).
# Reutilizamos los productos de Odoo: nombre, precio, venta y archivado ya existen.
# Un pack es otro producto vendible con tres componentes: juego, consola y accesorio.

from odoo import api, fields, models
from odoo.exceptions import ValidationError


class ProductTemplate(models.Model):
    _inherit = "product.template"

    # Sin default ni required: los productos ajenos a la tienda quedan vacíos.
    game_kind = fields.Selection([
        ("game", "Videojuego"),
        ("console", "Consola"),
        ("accessory", "Accesorio"),
        ("bundle", "Pack"),
    ], string="Tipo Game Store")
    # Many2many: un juego tiene varios géneros y un género varios juegos.
    game_genre_ids = fields.Many2many("game.genre", string="Géneros")

    # Tres Many2one al mismo modelo. Cada dominio exige un tipo distinto.
    # El dominio solo filtra el desplegable; la integridad la da el constrains.
    game_title_id = fields.Many2one(
        "product.template", string="Videojuego",
        domain=[("active", "=", True), ("sale_ok", "=", True),
                ("game_kind", "=", "game")],
    )
    game_console_id = fields.Many2one(
        "product.template", string="Consola",
        domain=[("active", "=", True), ("sale_ok", "=", True),
                ("game_kind", "=", "console")],
    )
    game_accessory_id = fields.Many2one(
        "product.template", string="Accesorio",
        domain=[("active", "=", True), ("sale_ok", "=", True),
                ("game_kind", "=", "accessory")],
    )
    # Calculado y almacenado. El precio del pack es list_price y lo fija el usuario.
    game_savings = fields.Float(
        string="Ahorro", compute="_compute_game_savings", store=True,
    )

    # Dependencias con punto: si cambia el precio de la consola, se recalcula
    # el ahorro de todos los packs que la contienen.
    @api.depends("game_kind", "list_price", "game_title_id.list_price",
                 "game_console_id.list_price", "game_accessory_id.list_price")
    def _compute_game_savings(self):
        for product in self:
            if (product.game_kind == "bundle" and product.game_title_id
                    and product.game_console_id and product.game_accessory_id):
                product.game_savings = (
                    product.game_title_id.list_price
                    + product.game_console_id.list_price
                    + product.game_accessory_id.list_price
                    - product.list_price
                )
            else:
                product.game_savings = 0

    # Al cambiar el tipo en el formulario: si deja de ser pack, se vacían los componentes.
    @api.onchange("game_kind")
    def _onchange_game_kind(self):
        if self.game_kind != "bundle":
            self.game_title_id = False
            self.game_console_id = False
            self.game_accessory_id = False

    # Validación al guardar. Se reutiliza una sola comprobación para los tres
    # componentes mediante una lista de tuplas (registro, tipo esperado, etiqueta).
    @api.constrains("game_kind", "list_price", "game_title_id",
                    "game_console_id", "game_accessory_id")
    def _check_game_product(self):
        for product in self:
            if product.game_kind and product.list_price < 0:
                raise ValidationError("El precio de un producto Game Store no puede ser negativo.")
            if product.game_kind == "bundle":
                components = [
                    (product.game_title_id, "game", "videojuego"),
                    (product.game_console_id, "console", "consola"),
                    (product.game_accessory_id, "accessory", "accesorio"),
                ]
                for component, kind, label in components:
                    if not component:
                        raise ValidationError(f"El pack debe tener un {label}.")
                    if (component.game_kind != kind or not component.active
                            or not component.sale_ok):
                        raise ValidationError(f"Selecciona un {label} activo, vendible y del tipo correcto.")
