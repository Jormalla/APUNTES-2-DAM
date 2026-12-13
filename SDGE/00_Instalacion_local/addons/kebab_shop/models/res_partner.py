# HERENCIA DE CONTACTOS: mostramos los encargos del contacto real de Odoo.
# No creamos un modelo de clientes duplicado; la relación inversa aprovecha partner_id.

from odoo import fields, models


class ResPartner(models.Model):
    _inherit = "res.partner"

    # One2many inverso: al abrir un contacto se consultan los encargos que
    # apuntan a él. Las reglas de registro de kebab.order siguen limitando
    # qué encargos puede ver el usuario. La vista es de solo consulta.
    kebab_order_ids = fields.One2many("kebab.order", "partner_id", string="Encargos Kebab Shop")
