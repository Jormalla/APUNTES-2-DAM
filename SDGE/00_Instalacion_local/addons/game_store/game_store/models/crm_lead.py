# HERENCIA DE CRM (extra, como el T06): juego de interés en una oportunidad.
# Many2one a un registro real del catálogo, no un texto libre.

from odoo import fields, models


class CrmLead(models.Model):
    _inherit = "crm.lead"

    game_interest_id = fields.Many2one(
        "product.template", string="Videojuego de interés",
        domain=[("game_kind", "=", "game")],
    )
    game_units = fields.Integer(string="Unidades estimadas")
