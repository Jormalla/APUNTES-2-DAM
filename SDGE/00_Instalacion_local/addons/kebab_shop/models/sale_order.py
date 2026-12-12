# -*- coding: utf-8 -*-
from odoo import fields, models


class SaleOrder(models.Model):
    _inherit = 'sale.order'

    kebab_order_id = fields.Many2one(
        'kebab.order', string='Encargo Kebab Shop', ondelete='restrict',
        copy=False, index=True,
        groups='kebab_shop.group_kebab_employee',
    )
