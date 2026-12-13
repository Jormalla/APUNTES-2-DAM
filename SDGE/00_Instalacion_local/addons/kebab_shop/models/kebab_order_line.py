# LÍNEA DE ENCARGO: un producto, una cantidad y un precio guardado.
# Es el lado Many2one de la relación con kebab.order. Un menú se guarda como
# un solo producto, no como tres líneas de ingredientes.

from odoo import api, fields, models
from odoo.exceptions import ValidationError


class KebabOrderLine(models.Model):
    _name = "kebab.order.line"
    _description = "Línea de encargo Kebab Shop"

    # ondelete="cascade": al borrar el encargo, PostgreSQL elimina sus líneas.
    # No significa que el empleado pueda borrar el encargo: eso lo decide el ACL.
    order_id = fields.Many2one(
        "kebab.order", string="Encargo", required=True, ondelete="cascade",
    )
    # AMPLIACIÓN: product.template es la ficha general; product.product es la
    # variante vendible que utiliza sale.order.line. Aunque aquí no hay variantes
    # configuradas, Odoo crea una variante por defecto para cada plantilla.
    # product_tmpl_id enlaza con la plantilla; la ruta con punto del dominio
    # permite filtrar por el campo kebab_kind que añadimos a esa plantilla.
    # ondelete="restrict" evita borrar un producto que sigue referenciado.
    product_id = fields.Many2one(
        "product.product", string="Producto", required=True, ondelete="restrict",
        domain=[("active", "=", True), ("sale_ok", "=", True),
                ("product_tmpl_id.kebab_kind", "in", ["main", "side", "drink", "menu"])],
    )
    quantity = fields.Integer(string="Cantidad", required=True, default=1)
    # Es un Float normal, no related ni compute. Conserva el precio acordado
    # aunque más adelante se modifique list_price en la carta.
    unit_price = fields.Float(string="Precio unitario")
    subtotal = fields.Float(string="Subtotal", compute="_compute_subtotal", store=True)

    # El subtotal solo depende de cantidad y precio de esta línea. El total
    # del encargo depende a su vez de estos subtotales.
    @api.depends("quantity", "unit_price")
    def _compute_subtotal(self):
        for line in self:
            line.subtotal = line.quantity * line.unit_price

    # El onchange propone el precio al seleccionar el producto, sin impedir
    # que el empleado lo edite después. No se ejecuta automáticamente al crear
    # registros desde Python, XML o importación: en esos casos se da el precio.
    @api.onchange("product_id")
    def _onchange_product_id(self):
        # Expresión condicional de Python: valor_si_verdadero if condición else otro.
        # Si no se ha seleccionado producto, asigna 0; si existe, toma list_price
        # de su plantilla. Equivale a un if/else de varias líneas.
        self.unit_price = self.product_id.product_tmpl_id.list_price if self.product_id else 0

    # Comprobación de servidor, independiente del desplegable. Se validan
    # los campos cuando intervienen en create/write; no se controla un cambio
    # posterior de los productos relacionados que no escriba en esta línea.
    @api.constrains("quantity", "unit_price", "product_id")
    def _check_line_values(self):
        for line in self:
            if line.quantity <= 0:
                raise ValidationError("La cantidad debe ser mayor que cero.")
            if line.unit_price < 0:
                raise ValidationError("El precio unitario no puede ser negativo.")
            # Guardamos el recordset relacionado en una variable para no repetir la ruta.
            # not in rechaza cualquier tipo que no sea uno de los cuatro de Kebab Shop.
            product = line.product_id
            if (not product.active or not product.sale_ok
                    or product.product_tmpl_id.kebab_kind not in ("main", "side", "drink", "menu")):
                raise ValidationError("Selecciona un producto activo y vendible de Kebab Shop.")
