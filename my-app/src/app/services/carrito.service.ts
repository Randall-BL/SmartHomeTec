import { Injectable } from '@angular/core';

@Injectable({
  providedIn: 'root',
})
export class CarritoService {
  private productoEnCarrito: any = null; // Solo un producto

  constructor() {}

  // Método para añadir un producto al carrito (reemplaza el anterior)
  anadirProducto(producto: any) {
    this.productoEnCarrito = producto;
  }

  // Método para obtener el producto del carrito
  obtenerProducto() {
    return this.productoEnCarrito;
  }

  // Método para vaciar el carrito
  vaciarCarrito() {
    this.productoEnCarrito = null;
  }

  // Método para reducir la cantidad de un producto
  reducirCantidadProducto() {
    if (this.productoEnCarrito && this.productoEnCarrito.Cantidad > 0) {
      this.productoEnCarrito.Cantidad -= 1;
    }
  }
}
