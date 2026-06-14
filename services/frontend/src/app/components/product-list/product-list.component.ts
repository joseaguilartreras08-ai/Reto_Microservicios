import { Component, OnInit } from '@angular/core';
import { ApiService } from '../../services/api.service';

@Component({
  selector: 'app-product-list',
  templateUrl: './product-list.component.html',
  styleUrls: ['./product-list.component.css']
})
export class ProductListComponent implements OnInit {
  products: any[] = [];

  constructor(private api: ApiService) {}

  ngOnInit(): void {
    this.api.get<any[]>('/catalog/products').subscribe(p => this.products = p);
  }

  addToCart(p: any){
    const cart = JSON.parse(localStorage.getItem('cart')||'[]');
    const existing = cart.find((c: any) => c.productId === p.id);
    if (existing) {
      existing.quantity = Number(existing.quantity) + 1;
    } else {
      cart.push({
        productId: p.id,
        name: p.name || p.title || ('Producto ' + p.id),
        price: p.price || p.unitPrice || 0,
        image: p.image || '',
        quantity: 1
      });
    }
    localStorage.setItem('cart', JSON.stringify(cart));
    alert('Añadido al carrito');
  }
}
