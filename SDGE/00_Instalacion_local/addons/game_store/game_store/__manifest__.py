# MANIFIESTO: registro del módulo y orden de carga.
# Equivale a kebab_shop/__manifest__.py. Los comentarios «AMPLIACIÓN» marcan
# los mismos patrones que el profesor señala como no vistos de forma explícita.

{
    "name": "Game Store",
    "version": "18.0.1.0.0",
    "summary": "Gestión de una tienda de videojuegos: catálogo, packs y reservas",
    "category": "Sales",
    "license": "LGPL-3",
    # base: contactos y usuarios · product: catálogo · sale: presupuestos
    # sales_team: grupos de Ventas · crm: oportunidades (extensión extra)
    "depends": ["base", "product", "sale", "sales_team", "crm"],
    # Orden: grupos → ACL → datos → vistas y acciones → vistas heredadas → menús.
    "data": [
        "security/game_security.xml",
        "security/ir.model.access.csv",
        "data/game_product_data.xml",
        "views/game_genre_views.xml",
        "views/product_template_views.xml",
        "views/game_reservation_views.xml",
        "views/res_partner_views.xml",
        "views/sale_order_views.xml",
        "views/crm_lead_views.xml",
        "views/game_menus.xml",
    ],
    # Solo se carga en bases con datos de demostración.
    "demo": ["demo/game_demo.xml"],
    "application": True,
    "installable": True,
}
