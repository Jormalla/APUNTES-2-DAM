# -*- coding: utf-8 -*-
from odoo import fields, models


class ResPartner(models.Model):
    _inherit = 'res.partner'

    kebab_order_ids = fields.One2many(
        'kebab.order', 'partner_id', string='Encargos Kebab Shop',
        groups='kebab_shop.group_kebab_employee',
    )
