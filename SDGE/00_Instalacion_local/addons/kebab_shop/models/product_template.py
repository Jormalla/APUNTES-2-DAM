# -*- coding: utf-8 -*-
from odoo import _, api, fields, models
from odoo.exceptions import ValidationError

KEBAB_KINDS = [
    ('main', 'Plato'),
    ('side', 'Acompañamiento'),
    ('drink', 'Bebida'),
    ('menu', 'Menú'),
]


class ProductTemplate(models.Model):
    _inherit = 'product.template'

    kebab_kind = fields.Selection(KEBAB_KINDS, string='Tipo Kebab Shop')
    kebab_main_id = fields.Many2one(
        'product.template', string='Plato principal',
        domain="[('kebab_kind', '=', 'main'), ('active', '=', True), ('sale_ok', '=', True)]",
    )
    kebab_side_id = fields.Many2one(
        'product.template', string='Acompañamiento',
        domain="[('kebab_kind', '=', 'side'), ('active', '=', True), ('sale_ok', '=', True)]",
    )
    kebab_drink_id = fields.Many2one(
        'product.template', string='Bebida',
        domain="[('kebab_kind', '=', 'drink'), ('active', '=', True), ('sale_ok', '=', True)]",
    )
    kebab_savings = fields.Float(
        string='Ahorro', compute='_compute_kebab_savings', digits='Product Price',
    )

    @api.depends(
        'kebab_kind', 'list_price',
        'kebab_main_id.list_price', 'kebab_side_id.list_price', 'kebab_drink_id.list_price',
    )
    def _compute_kebab_savings(self):
        for product in self:
            if (product.kebab_kind == 'menu' and product.kebab_main_id
                    and product.kebab_side_id and product.kebab_drink_id):
                components = (product.kebab_main_id.list_price
                              + product.kebab_side_id.list_price
                              + product.kebab_drink_id.list_price)
                product.kebab_savings = components - product.list_price
            else:
                product.kebab_savings = 0.0

    @api.onchange('kebab_kind')
    def _onchange_kebab_kind(self):
        if self.kebab_kind != 'menu':
            self.kebab_main_id = False
            self.kebab_side_id = False
            self.kebab_drink_id = False

    @api.constrains('kebab_kind', 'kebab_main_id', 'kebab_side_id', 'kebab_drink_id')
    def _check_kebab_menu_components(self):
        expected = (
            ('kebab_main_id', 'main', _('plato principal')),
            ('kebab_side_id', 'side', _('acompañamiento')),
            ('kebab_drink_id', 'drink', _('bebida')),
        )
        for product in self:
            if product.kebab_kind != 'menu':
                continue
            for field_name, kind, label in expected:
                component = product[field_name]
                if not component:
                    raise ValidationError(
                        _('El menú "%(menu)s" necesita un %(label)s.',
                          menu=product.name, label=label))
                if component.kebab_kind != kind or not component.active or not component.sale_ok:
                    raise ValidationError(
                        _('El %(label)s del menú "%(menu)s" debe ser un producto activo, '
                          'vendible y de tipo correcto.',
                          label=label, menu=product.name))

    @api.constrains('kebab_kind', 'list_price')
    def _check_kebab_price(self):
        for product in self:
            if product.kebab_kind and product.list_price < 0:
                raise ValidationError(
                    _('El producto "%s" de Kebab Shop no puede tener precio de venta negativo.',
                      product.name))
