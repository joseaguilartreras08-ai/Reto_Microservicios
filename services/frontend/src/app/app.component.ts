import { Component } from '@angular/core';
import { ApiService } from './services/api.service';

interface ProductItem {
  sku: string;
  name: string;
  price: number;
  category: string;
  description: string;
  image: string;
  stock: number;
  rating: number;
}

interface CategoryItem {
  title: string;
  subtitle: string;
  icon: string;
  image: string;
}

interface ServiceItem {
  title: string;
  description: string;
  icon: string;
  image?: string;
}

interface CartItem {
  sku: string;
  name: string;
  image: string;
  qty: number;
  price: number;
}

interface ChatMessage {
  sender: 'user' | 'assistant';
  text: string;
}

@Component({
  selector: 'app-root',
  templateUrl: './app.component.html',
  styleUrls: ['./app.component.css']
})
export class AppComponent {
  showCart = false;
  showLogin = false;
  showCheckout = false;
  purchaseComplete = false;

  products: ProductItem[] = [
    {
      sku: 'PC-GAMER-01',
      name: 'Valorant Storm PC',
      price: 1599.99,
      category: 'PC Gamer',
      description: 'RTX 4080, Intel Core i9, 32GB DDR5 y SSD 2TB para gaming alto rendimiento.',
      image: 'https://www2.claro.com.co/portal/co/noticias/imagenes/1622208712077-7-Caracteristicas-de-los-computadores-de-videojuegos.jpg',
      stock: 8,
      rating: 5
    },
    {
      sku: 'GPU-RTX4080',
      name: 'NVIDIA GeForce RTX 4080',
      price: 949.99,
      category: 'GPU',
      description: '12GB GDDR6X, ray tracing y cooling premium para experiencias 4K fluidas.',
      image: 'https://www.nvidia.com/content/dam/en-zz/Solutions/geforce/ada/rtx-4080/geforce-rtx-4080-super-og-1200x630.jpg',
      stock: 12,
      rating: 4
    },
    {
      sku: 'SSD-2TB',
      name: 'SSD NVMe 2TB Gen4',
      price: 229.99,
      category: 'SSD',
      description: 'Lectura 7000MB/s, carga instantánea y espacio para juegos y proyectos.',
      image: 'https://http2.mlstatic.com/D_NQ_NP_720402-MCO97663238069_112025-O.webp',
      stock: 20,
      rating: 4
    },
    {
      sku: 'RAM-32GB',
      name: 'Memoria RGB DDR5 32GB',
      price: 199.99,
      category: 'RAM',
      description: 'Kit 2x16GB 6400MHz con iluminación premium y estabilidad total.',
      image: 'https://enjoyvideogames.com.co/wp-content/uploads/2025/10/20-982-058-01.webp',
      stock: 14,
      rating: 4
    },
    {
      sku: 'MON-34CURV',
      name: 'Monitor Curvo 34" UltraWide',
      price: 549.99,
      category: 'Monitor',
      description: '144Hz, QHD y panel curvo para inmersión total en juegos y edición.',
      image: 'https://www.lg.com/ar/images/monitores/MD05832450/gallery/medium01.jpg',
      stock: 10,
      rating: 5
    },
    {
      sku: 'KB-MECH-RED',
      name: 'Teclado Mecánico RGB',
      price: 129.99,
      category: 'Teclado',
      description: 'Switches rojos, iluminación personalizable y descanso ergonómico.',
      image: 'https://agaval.vtexassets.com/arquivos/ids/2004313-800-600?v=638652955170630000&width=800&height=600&aspect=true',
      stock: 16,
      rating: 4
    }
  ];

  categories: CategoryItem[] = [
    {
      title: 'PCs Gamer',
      subtitle: 'Equipos listos para jugar.',
      icon: 'fa-solid fa-desktop',
      image: 'https://www.pcware.com.co/wp-content/uploads/elementor/thumbs/comparing-Gamer-Laptops-and-Gamer-Desktop-PCs-qtr9ydqbnczsip1nbvczxk9flbklzdhm9lz46d2beo.jpg'
    },
    {
      title: 'GPUs',
      subtitle: 'Tarjetas gráficas top.',
      icon: 'fa-solid fa-microchip',
      image: 'https://static0.xdaimages.com/wordpress/wp-content/uploads/wm/2025/03/rtx-5090-desk.jpg?w=1600&h=900&fit=crop'
    },
    {
      title: 'Accesorios',
      subtitle: 'Teclados, mouse y monitores.',
      icon: 'fa-solid fa-keyboard',
      image: 'https://m.media-amazon.com/images/I/61mR4-4nu9L._AC_UF894,1000_QL80_.jpg'
    },
    {
      title: 'Almacenamiento',
      subtitle: 'SSD y memorias rápidas.',
      icon: 'fa-solid fa-memory',
      image: 'https://m.media-amazon.com/images/S/aplus-media-library-service-media/6d93732b-0fb2-4c20-8447-c33f948006a6.__CR0,438,3334,2062_PT0_SX970_V1___.jpg'
    },
    {
      title: 'Monitores',
      subtitle: 'Pantallas inmersivas.',
      icon: 'fa-solid fa-tv',
      image: 'https://i.blogs.es/9e8d7c/monitores/1366_2000.jpg'
    },
    {
      title: 'Memoria RAM',
      subtitle: 'Velocidad y estabilidad.',
      icon: 'fa-solid fa-database',
      image: 'https://assets.encargomio.com/img/products/CORSAIR_VENGEANCE_RG/17322038421.jpg'
    }
  ];

  services: ServiceItem[] = [
    {
      title: 'Diagnóstico rápido',
      description: 'Revisión experta para tu PC en menos de 24 horas.',
      icon: 'fa-solid fa-stethoscope'
    },
    {
      title: 'Mantenimiento premium',
      description: 'Limpieza interna y optimización de sistema.',
      icon: 'fa-solid fa-broom'
    },
    {
      title: 'Instalación y upgrade',
      description: 'Actualización de hardware y drivers sin complicaciones.',
      icon: 'fa-solid fa-gears'
    },
    {
      title: 'Soporte dedicado',
      description: 'Asesoría rápida para elegir el mejor equipo.',
      icon: 'fa-solid fa-headset'
    }
  ];

  cartItems: CartItem[] = [];
  loginEmail = '';
  loginPassword = '';
  loginMessage = '';

  assistantChatOpen = false;
  chatInput = '';
  chatMessages: ChatMessage[] = [
    {
      sender: 'assistant',
      text: 'Hola, soy tu asistente de hardware. Puedo ayudarte a elegir PC, comparar componentes, resolver dudas de stock, envío y compatibilidad.'
    }
  ];

  constructor(private api: ApiService) {}

  get isLoggedIn(): boolean {
    return this.api.isLoggedIn;
  }

  get tokenRemainingSeconds(): number | null {
    return this.api.getTokenRemainingSeconds();
  }

  logout(): void {
    this.api.logout();
    this.loginMessage = 'Sesión cerrada. Ingresa nuevamente para pagar.';
  }

  addToCart(product: ProductItem): void {
    const existing = this.cartItems.find(item => item.sku === product.sku);
    if (existing) {
      existing.qty += 1;
    } else {
      this.cartItems.push({
        sku: product.sku,
        name: product.name,
        image: product.image,
        qty: 1,
        price: product.price
      });
    }
    this.showCart = true;
  }

  removeFromCart(item: CartItem): void {
    this.cartItems = this.cartItems.filter(cartItem => cartItem.sku !== item.sku);
  }

  updateQty(item: CartItem, value: string): void {
    const qty = Number(value);
    if (qty >= 1) {
      const existing = this.cartItems.find(cartItem => cartItem.sku === item.sku);
      if (existing) {
        existing.qty = qty;
      }
    }
  }

  toggleCart(): void {
    this.showCart = !this.showCart;
  }

  closeCart(): void {
    this.showCart = false;
  }

  openLogin(): void {
    this.loginMessage = '';
    this.loginEmail = '';
    this.loginPassword = '';
    this.showLogin = true;
  }

  closeLogin(): void {
    this.showLogin = false;
  }

  login(): void {
    if (!this.loginEmail || !this.loginPassword) {
      this.loginMessage = 'Ingresa usuario y contraseña.';
      return;
    }

    if (this.loginEmail.toLowerCase() === 'admin' && this.loginPassword === '1234') {
      const token = `admin-${Math.random().toString(36).slice(2)}-${Date.now()}`;
      this.api.setToken(token, 3600);
      this.loginMessage = 'Login admin exitoso. Token válido por 1 hora.';
      this.closeLogin();
      return;
    }

    this.api.post<any>('/auth/login', { email: this.loginEmail, password: this.loginPassword }).subscribe({
      next: res => {
        if (res?.token) {
          this.api.setToken(res.token, 3600);
          this.loginMessage = 'Login correcto. Token guardado.';
          this.closeLogin();
        } else {
          this.loginMessage = 'Login falló: token no recibido.';
        }
      },
      error: () => {
        this.loginMessage = 'Login falló. Revisa usuario/contraseña.';
      }
    });
  }

  checkout(): void {
    if (!this.cartItems.length) {
      return;
    }

    if (!this.api.isLoggedIn) {
      this.loginMessage = 'Debes iniciar sesión antes de completar la compra. Si tu sesión expiró, ingresa nuevamente.';
      this.showLogin = true;
      return;
    }

    this.showCheckout = true;
    this.showCart = false;
  }

  closeCheckout(): void {
    this.showCheckout = false;
    this.purchaseComplete = false;
  }

  completePurchase(): void {
    this.cartItems = [];
    this.showCheckout = false;
    this.purchaseComplete = true;
  }

  toggleAssistantChat(): void {
    this.assistantChatOpen = !this.assistantChatOpen;
  }

  sendAssistantMessage(): void {
    const trimmedMessage = this.chatInput.trim();
    if (!trimmedMessage) {
      return;
    }

    this.chatMessages.push({ sender: 'user', text: trimmedMessage });
    const answer = this.generateAssistantResponse(trimmedMessage);
    this.chatMessages.push({ sender: 'assistant', text: answer });
    this.chatInput = '';
  }

  private generateAssistantResponse(question: string): string {
    const q = question.toLowerCase();

    if (q.includes('precio') || q.includes('coste') || q.includes('valor')) {
      return 'Los precios pueden variar según disponibilidad. Para ahorrar, busca combos e incluye accesorios en la misma compra.';
    }

    if (q.includes('stock') || q.includes('disponible') || q.includes('existencia')) {
      return 'Algunos productos tienen stock limitado. Agrega el artículo al carrito y confirma pronto para asegurar la compra.';
    }

    if (q.includes('envío') || q.includes('entrega') || q.includes('llegar')) {
      return 'El envío estándar llega en 3-5 días hábiles. Si necesitas antes, revisa la opción express al finalizar tu compra.';
    }

    if (q.includes('pc') || q.includes('gamer') || q.includes('equipo')) {
      return 'Para gaming, lo ideal es un procesador potente, 16GB+ de RAM y una GPU de alto rendimiento. También considera un buen monitor y refrigeración.';
    }

    if (q.includes('gpu') || q.includes('tarjeta') || q.includes('nvidia')) {
      return 'Las GPUs NVIDIA son excelentes para gaming y renderizado. Si quieres una experiencia 4K fluida, busca una RTX 4080 o superior.';
    }

    if (q.includes('monitor') || q.includes('pantalla') || q.includes('144hz')) {
      return 'Un monitor QHD con 144Hz o más ofrece gran fluidez. Para streaming, un buen equilibrio es 144Hz con panel IPS o VA.';
    }

    if (q.includes('compatibilidad') || q.includes('motherboard') || q.includes('placa')) {
      return 'Verifica que el socket del procesador coincida con la placa base y que la RAM sea compatible con la frecuencia soportada.';
    }

    if (q.includes('especial') || q.includes('recomendado') || q.includes('mejor')) {
      return 'Para una buena PC balanceada, prioriza CPU y GPU de la misma generación, 16GB de RAM y un SSD NVMe rápido.';
    }

    if (q.includes('presupuesto') || q.includes('barato') || q.includes('econom')) {
      return 'Si buscas ahorrar, elige una GPU de gama media alta, un SSD de 1TB y mantén 16GB de RAM en lugar de 32GB si el presupuesto es limitado.';
    }

    const fallbackResponses = [
      'También puedo ayudarte a elegir componentes, comparar precios y resolver dudas de envío o stock.',
      'Si quieres, dime qué uso le darás al PC y te recomiendo la mejor configuración.',
      'Puedo sugerir componentes para gaming, trabajo o productividad. Pregunta cualquier cosa.',
      'Si necesitas ayuda con compatibilidad o rendimiento, escríbeme y te explico paso a paso.'
    ];

    return fallbackResponses[Math.floor(Math.random() * fallbackResponses.length)];
  }

  get cartQuantity(): number {
    return this.cartItems.reduce((total, item) => total + item.qty, 0);
  }

  get cartTotal(): string {
    return this.cartItems.reduce((total, item) => total + item.qty * item.price, 0).toFixed(2);
  }
}
