# Cada import hace que Odoo cargue el archivo Python y registre sus campos/modelos.
# Añadir una vista sin importar el modelo puede dar «el campo no existe».

from . import product_template
from . import kebab_order
from . import kebab_order_line
from . import res_partner
from . import sale_order
