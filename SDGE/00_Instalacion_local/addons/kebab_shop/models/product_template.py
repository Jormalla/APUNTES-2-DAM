# CARTA Y MENÚS (herencia de modelos, como en los tutoriales 5 y 6).
# Reutilizamos los productos de Odoo: nombre, precio, venta y archivado ya existen.
# _inherit sin _name amplía el modelo existente; no crea una tabla de catálogo aparte.

from odoo import api, fields, models
from odoo.exceptions import ValidationError


class ProductTemplate(models.Model):
    _inherit = "product.template"

    # Sin default ni required: los productos que no pertenecen a la tienda
    # pueden dejar el tipo vacío. Las claves técnicas se usan en dominios y código.
    kebab_kind = fields.Selection([
        ("main", "Plato"),
        ("side", "Acompañamiento"),
        ("drink", "Bebida"),
        ("menu", "Menú"),
    ], string="Tipo Kebab Shop")
    # Los tres Many2one apuntan al mismo modelo, pero cada dominio exige
    # un tipo diferente. Las condiciones de una lista de dominio se combinan
    # por AND. El dominio filtra el desplegable, pero no garantiza la integridad.
    kebab_main_id = fields.Many2one(
        "product.template", string="Plato",
        domain=[("active", "=", True), ("sale_ok", "=", True),
                ("kebab_kind", "=", "main")],
    )
    # Componente de acompañamiento: solo activos, vendibles y de tipo side.
    kebab_side_id = fields.Many2one(
        "product.template", string="Acompañamiento",
        domain=[("active", "=", True), ("sale_ok", "=", True),
                ("kebab_kind", "=", "side")],
    )
    # Componente bebida: solo activos, vendibles y de tipo drink.
    kebab_drink_id = fields.Many2one(
        "product.template", string="Bebida",
        domain=[("active", "=", True), ("sale_ok", "=", True),
                ("kebab_kind", "=", "drink")],
    )
    # Campo calculado y almacenado: Odoo lo mantiene al cambiar dependencias.
    # El precio del menú sigue siendo list_price y lo fija el usuario.
    kebab_savings = fields.Float(
        string="Ahorro", compute="_compute_kebab_savings", store=True,
    )

    # Dependencias relacionales: kebab_main_id.list_price significa el precio
    # del registro seleccionado en ese Many2one. Así, cambiar Patatas también
    # recalcula el ahorro de los menús que contienen Patatas. No es onchange.
    @api.depends("kebab_kind", "list_price", "kebab_main_id.list_price",
                 "kebab_side_id.list_price", "kebab_drink_id.list_price")
    def _compute_kebab_savings(self):
        for product in self:
            # Un recordset Many2one vacío se evalúa como False. Solo hay ahorro
            # si se trata de un menú completo; no accedemos a precios de componentes vacíos.
            if (product.kebab_kind == "menu" and product.kebab_main_id
                    and product.kebab_side_id and product.kebab_drink_id):
                # Suma de precios por separado menos precio del menú. El resultado
                # puede ser negativo: no se limita a cero.
                product.kebab_savings = (
                    product.kebab_main_id.list_price
                    + product.kebab_side_id.list_price
                    + product.kebab_drink_id.list_price
                    - product.list_price
                )
            else:
                product.kebab_savings = 0

    # Se ejecuta al cambiar el tipo en el formulario. False limpia un Many2one.
    # No se usa para garantizar una regla de base de datos; para ello está constrains.
    @api.onchange("kebab_kind")
    def _onchange_kebab_kind(self):
        if self.kebab_kind != "menu":
            self.kebab_main_id = False
            self.kebab_side_id = False
            self.kebab_drink_id = False

    # Se comprueba al guardar cuando se crean/modifican los campos indicados.
    # ValidationError impide guardar el registro inválido. El dominio no basta.
    # No vigilamos cambios posteriores de tipo de los componentes ya usados en
    # menús: el enunciado excluye expresamente ese caso.
    @api.constrains("kebab_kind", "list_price", "kebab_main_id",
                    "kebab_side_id", "kebab_drink_id")
    def _check_kebab_product(self):
        for product in self:
            if product.kebab_kind and product.list_price < 0:
                raise ValidationError("El precio de un producto Kebab Shop no puede ser negativo.")
            if product.kebab_kind == "menu":
                # Cada tupla contiene (registro, tipo esperado, nombre para el mensaje).
                # Así reutilizamos una sola validación para plato, acompañamiento y bebida.
                # Las tuplas y el desempaquetado permiten evitar tres bloques repetidos.
                components = [
                    (product.kebab_main_id, "main", "plato"),
                    (product.kebab_side_id, "side", "acompañamiento"),
                    (product.kebab_drink_id, "drink", "bebida"),
                ]
                # En cada vuelta se extraen los tres elementos de la tupla en las variables.
                # Primero se comprueba que existe el registro, después su tipo y disponibilidad.
                for component, kind, label in components:
                    if not component:
                        raise ValidationError(f"El menú debe tener un {label}.")
                    if (component.kebab_kind != kind or not component.active
                            or not component.sale_ok):
                        raise ValidationError(f"Selecciona un {label} activo, vendible y del tipo correcto.")
