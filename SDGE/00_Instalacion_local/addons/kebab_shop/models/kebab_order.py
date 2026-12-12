# -*- coding: utf-8 -*-
from odoo import Command, _, api, fields, models
from odoo.exceptions import UserError


class KebabOrder(models.Model):
    _name = 'kebab.order'
    _description = 'Encargo de recogida'
    _order = 'pickup_at asc, id'

    name = fields.Char(string='Referencia', required=True)
    partner_id = fields.Many2one('res.partner', string='Cliente', required=True)
    pickup_at = fields.Datetime(string='Recogida', required=True)
    state = fields.Selection(
        [
            ('pending', 'Pendiente'),
            ('preparing', 'En preparación'),
            ('ready', 'Listo'),
            ('delivered', 'Entregado'),
            ('cancelled', 'Cancelado'),
        ],
        string='Estado', required=True, default='pending', copy=False,
    )
    line_ids = fields.One2many('kebab.order.line', 'order_id', string='Líneas')
    amount_total = fields.Float(
        string='Total', compute='_compute_amount_total', store=True,
        digits='Product Price',
    )
    notes = fields.Text(string='Observaciones')
    sale_order_ids = fields.One2many(
        'sale.order', 'kebab_order_id', string='Presupuestos', readonly=True,
    )

    @api.depends('line_ids.subtotal')
    def _compute_amount_total(self):
        for order in self:
            order.amount_total = sum(order.line_ids.mapped('subtotal'))

    # ------------------------------------------------------------------
    # Flujo de cocina
    # ------------------------------------------------------------------
    def action_start(self):
        for order in self:
            if order.state != 'pending':
                continue
            if not order.line_ids:
                raise UserError(_(
                    'No se puede empezar la preparación del encargo "%s" '
                    'porque no tiene ningún artículo.', order.name))
            order.state = 'preparing'

    def action_ready(self):
        for order in self:
            if order.state == 'preparing':
                order.state = 'ready'

    def action_deliver(self):
        for order in self:
            if order.state == 'ready':
                order.state = 'delivered'

    def action_cancel(self):
        for order in self:
            if order.state in ('pending', 'preparing'):
                order.state = 'cancelled'

    # ------------------------------------------------------------------
    # Presupuesto en Ventas
    # ------------------------------------------------------------------
    def action_create_quotation(self):
        self.ensure_one()
        if self.state != 'pending':
            raise UserError(_('Solo se puede crear un presupuesto de un encargo pendiente.'))
        if not self.line_ids:
            raise UserError(_('El encargo no tiene artículos para presupuestar.'))
        if self.sale_order_ids:
            return {
                'type': 'ir.actions.client',
                'tag': 'display_notification',
                'params': {
                    'title': _('Presupuesto ya creado'),
                    'message': _('Este encargo ya tiene un presupuesto vinculado.'),
                    'type': 'warning',
                    'sticky': False,
                },
            }
        sale_order = self.env['sale.order'].create({
            'partner_id': self.partner_id.id,
            'user_id': self.env.user.id,
            'kebab_order_id': self.id,
            'order_line': [
                Command.create({
                    'product_id': line.product_id.id,
                    'product_uom_qty': line.quantity,
                    'price_unit': line.unit_price,
                })
                for line in self.line_ids
            ],
        })
        return {
            'type': 'ir.actions.act_window',
            'name': _('Presupuesto'),
            'res_model': 'sale.order',
            'res_id': sale_order.id,
            'view_mode': 'form',
            'target': 'current',
        }
