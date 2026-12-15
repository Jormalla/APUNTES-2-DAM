# HERENCIA DE VENTAS: el presupuesto identifica su reserva de origen.

from odoo import fields, models


class SaleOrder(models.Model):
    _inherit = "sale.order"

    # Opcional: un presupuesto normal no tiene reserva.
    # restrict: no se puede borrar una reserva con presupuesto vinculado.
    # AMPLIACIÓN: copy=False evita arrastrar el enlace al duplicar el presupuesto.
    game_reservation_id = fields.Many2one(
        "game.reservation", string="Reserva Game Store", ondelete="restrict", copy=False,
    )

    # AMPLIACIÓN: restricción SQL (nombre, expresión, mensaje).
    # Como máximo un presupuesto por reserva; varios NULL están permitidos.
    _sql_constraints = [
        ("game_reservation_unique", "unique(game_reservation_id)",
         "La reserva ya tiene un presupuesto vinculado."),
    ]
