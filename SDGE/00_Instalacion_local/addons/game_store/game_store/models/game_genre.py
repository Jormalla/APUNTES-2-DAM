# GÉNEROS: modelo maestro sencillo (como pokestore.tag del T02).
# Se relaciona con los productos mediante un Many2many.

from odoo import fields, models


class GameGenre(models.Model):
    _name = "game.genre"
    _description = "Género de videojuego"
    _order = "name"

    name = fields.Char(string="Nombre", required=True)
    active = fields.Boolean(default=True)
