# -*- coding: utf-8 -*-
{
    'name': 'Kebab Shop',
    'version': '18.0.1.0.0',
    'summary': 'Carta, menús y encargos de recogida para Kebab Alhambra',
    'description': """
Gestión de la carta, los menús y los encargos de recogida de una tienda de
kebabs, integrada con Contactos y Ventas de Odoo.
    """,
    'category': 'Sales',
    'author': 'Jorge Martín Llaneli',
    'license': 'LGPL-3',
    'depends': ['contacts', 'sale'],
    'data': [
        # 1. Seguridad: grupos y reglas primero, accesos después
        'security/kebab_security.xml',
        'security/ir.model.access.csv',
        # 2. Datos iniciales (también sin demo)
        'data/kebab_product_data.xml',
        # 3. Vistas y acciones
        'views/product_template_views.xml',
        'views/kebab_order_views.xml',
        'views/res_partner_views.xml',
        'views/sale_order_views.xml',
        # 4. Menús al final: referencian acciones y grupos
        'views/kebab_menus.xml',
    ],
    'demo': [
        'demo/kebab_demo.xml',
    ],
    'application': True,
    'installable': True,
}
