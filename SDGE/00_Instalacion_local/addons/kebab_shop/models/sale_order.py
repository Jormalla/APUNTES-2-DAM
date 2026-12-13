# HERENCIA DE VENTAS: el presupuesto identifica su encargo de origen.
# Se conserva toda la funcionalidad estándar de sale.order.

from odoo import fields, models


class SaleOrder(models.Model):
    _inherit = "sale.order"

    # Relación opcional: un presupuesto normal puede no tener encargo.
    # restrict impide borrar el encargo si existe un presupuesto que lo referencia.
    # AMPLIACIÓN: copy=False evita arrastrar el enlace al duplicar un presupuesto.
    kebab_order_id = fields.Many2one(
        "kebab.order", string="Encargo Kebab Shop", ondelete="restrict", copy=False,
    )

    # Protege también frente a dos creaciones simultáneas del mismo presupuesto.
    # AMPLIACIÓN: restricción SQL declarada por el ORM de Odoo 18.
    # Cada tupla contiene nombre técnico, expresión SQL y mensaje de error.
    # unique(kebab_order_id) permite como máximo un presupuesto por encargo.
    # PostgreSQL permite varios NULL, por lo que los presupuestos normales
    # (sin encargo) siguen funcionando. Complementa la comprobación Python: si
    # dos usuarios crean el presupuesto casi a la vez, la base rechaza el segundo.
    # No hay que ejecutar ALTER TABLE manualmente.
    _sql_constraints = [
        ("kebab_order_unique", "unique(kebab_order_id)",
         "El encargo ya tiene un presupuesto vinculado."),
    ]
