# MANIFIESTO: registro del módulo y orden de carga.
# Los comentarios «AMPLIACIÓN» explican construcciones que no se desarrollan
# de forma explícita en los materiales de clase revisados. No son requisitos
# adicionales: el código activo implementa el encargo.

{
    "name": "Kebab Shop",
    "version": "18.0.1.0.0",
    "summary": "Gestión de una tienda de kebabs",
    "category": "Sales",
    "license": "LGPL-3",
    # Dependencias directas: base aporta contactos y usuarios, product el catálogo,
    # sale los presupuestos y sales_team los grupos comerciales. Odoo las carga
    # antes de nuestro addon; no copiamos los modelos de esos módulos.
    "depends": ["base", "product", "sale", "sales_team"],
    # El orden importa: grupos antes de ACL y de vistas que los referencian;
    # productos antes de las vistas; acciones antes de menús. Los modelos Python
    # se registran mediante los imports antes de cargar estos XML.
    "data": [
        "security/kebab_security.xml",
        "security/ir.model.access.csv",
        "data/kebab_product_data.xml",
        "views/product_template_views.xml",
        "views/kebab_order_views.xml",
        "views/res_partner_views.xml",
        "views/sale_order_views.xml",
        "views/kebab_menus.xml",
    ],
    # Datos opcionales de ejemplo. A diferencia de data, solo se cargan si
    # la base/módulo se instala con datos de demostración.
    "demo": ["demo/kebab_demo.xml"],
    "application": True,
    "installable": True,
}
