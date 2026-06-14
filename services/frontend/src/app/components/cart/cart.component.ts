import { Component } from '@angular/core';
import { ApiService } from '../../services/api.service';

@Component({
  selector: 'app-cart',
  templateUrl: './cart.component.html',
  styleUrls: ['./cart.component.css']
})
export class CartComponent {
  items: any[] = [];

  constructor(private api: ApiService) { this.load(); }

  load() {
    this.items = JSON.parse(localStorage.getItem('cart') || '[]');
  }

  save() {
    localStorage.setItem('cart', JSON.stringify(this.items));
  }

  inc(item: any) {
    item.quantity = Number(item.quantity) + 1;
    this.save();
  }

  dec(item: any) {
    if (item.quantity > 1) {
      item.quantity = Number(item.quantity) - 1;
      this.save();
    } else {
      this.remove(item);
    }
  }

  remove(item: any) {
    this.items = this.items.filter(i => i.productId !== item.productId);
    this.save();
  }

  get total(): string {
    const t = this.items.reduce((s, it) => s + (Number(it.price) || 0) * Number(it.quantity || 0), 0);
    return t.toFixed(2);
  }

  checkout() {
    const body = { items: this.items };
    this.api.post('/orders', body).subscribe({
      next: (res: any) => { alert('Orden creada: ' + (res.id || 'OK')); localStorage.removeItem('cart'); this.load(); },
      error: (err: any) => { alert('Error: ' + JSON.stringify(err.error || err)); }
    });
  }
}
