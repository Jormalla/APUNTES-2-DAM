from odoo import fields, models
class PokeStoreRequestChannel(models.Model):
    _name = "pokestore.request.channel"
    _description="Canal de entrada Pokestore"
    _order="name"

    name = fields.Char(string='Nombre', required=True)
    active = fields.Boolean(string='Activo', default=True)