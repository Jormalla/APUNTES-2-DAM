# HERENCIA DE CONTACTOS: perfil de jugador (como el T05) y reservas del contacto.
# No se crea un modelo de clientes duplicado.

from odoo import fields, models


class ResPartner(models.Model):
    _inherit = "res.partner"

    game_gamertag = fields.Char(string="Gamertag")
    game_platform = fields.Selection([
        ("playstation", "PlayStation"),
        ("xbox", "Xbox"),
        ("nintendo", "Nintendo"),
        ("pc", "PC"),
    ], string="Plataforma favorita")
    # One2many inverso de game.reservation.partner_id. Las reglas de registro
    # siguen limitando qué reservas puede ver cada usuario.
    game_reservation_ids = fields.One2many(
        "game.reservation", "partner_id", string="Reservas Game Store",
    )
