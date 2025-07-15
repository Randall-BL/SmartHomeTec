import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { HttpClientModule } from '@angular/common/http';
import { DistribuidoresService } from '../../../services/distribuidor.service';
import { NgForOf } from '@angular/common';
import { CarritoService } from '../../../services/carrito.service';  

@Component({
  selector: 'app-tienda',
  standalone: true,
  imports: [FormsModule, HttpClientModule, NgForOf, RouterLink],
  templateUrl: './tienda.component.html',
  styleUrl: './tienda.component.css',
  providers: [DistribuidoresService] 
})
export class TiendaComponent implements OnInit {
  productos: any[] = [];

  constructor(
    private router: Router,
    private distribuidoresService: DistribuidoresService,
    private carritoService: CarritoService 
  ) {}

  ngOnInit() {
    this.distribuidoresService.getDistribuidoresConProductos().subscribe(
      (data) => {
        this.productos = [];
        data.forEach((distribuidor: any) => {
          if (distribuidor.dispositivos && distribuidor.cantidad) {
            distribuidor.dispositivos.forEach((dispositivo: string, index: number) => {
              // Asegurarse de incluir el ID del distribuidor
              this.productos.push({
                Nombre: dispositivo,
                Cantidad: distribuidor.cantidad[index],
                Distribuidor: distribuidor.nombre,
                Region: distribuidor.region,
                DistribuidorId: distribuidor.id // Asegúrate de que el ID del distribuidor esté disponible
              });
            });
          }
        });
      },
      (error) => {
        console.error('Error al obtener los productos:', error);
      }
    );
  }

  anadirAlCarrito(producto: any) {
    console.log('Producto que se intenta añadir al carrito:', producto); // Verificamos si se está añadiendo el ID
    this.carritoService.anadirProducto(producto);  
    alert(`Producto ${producto.Nombre} añadido al carrito`);
    this.router.navigate(['/carrito']);
  }
}
