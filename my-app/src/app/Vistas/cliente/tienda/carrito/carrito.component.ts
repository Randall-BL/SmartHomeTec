import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { HttpClientModule } from '@angular/common/http';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { CarritoService } from '../../../../services/carrito.service';  
import { DistribuidoresService } from '../../../../services/distribuidor.service';  
import { PedidoService } from '../../../../services/pedido.service';  // Asegúrate de importar PedidoService
import { FacturaService } from '../../../../services/factura.service';  // Asegúrate de importar FacturaService
import { AuthService } from '../../../../services/auth.service';  // Asegúrate de importar AuthService

@Component({
  selector: 'app-carrito',
  standalone: true,
  imports: [FormsModule, HttpClientModule, CommonModule],
  templateUrl: './carrito.component.html',
  styleUrls: ['./carrito.component.css'],
  providers: [DistribuidoresService, PedidoService, FacturaService]  // Asegúrate de incluir FacturaService en los providers
})
export class CarritoComponent implements OnInit {
  producto: any = null;
  clienteId: number | null = null;
  clienteEmail: string | null = null;

  constructor(
    private router: Router,
    private carritoService: CarritoService,
    private distribuidoresService: DistribuidoresService,  
    private pedidoService: PedidoService,  // Inyectar PedidoService
    private facturaService: FacturaService,  // Inyectar FacturaService
    private authService: AuthService  // Inyectar AuthService
  ) {}

  ngOnInit() {
    this.producto = this.carritoService.obtenerProducto();
    this.clienteId = this.authService.getClienteId();  // Obtener cliente ID
    this.clienteEmail = this.authService.getClienteEmail();  // Obtener cliente Email

    console.log("Producto en carrito:", this.producto);  // Verificar producto
    console.log("Cliente ID:", this.clienteId);  // Verificar cliente ID
    console.log("Cliente Email:", this.clienteEmail);  // Verificar cliente Email
  }

  backToTienda() {
    if (this.producto) {
      alert(`Compra del producto ${this.producto.Nombre} cancelada`);
      this.carritoService.vaciarCarrito();  
    }
    this.router.navigate(['/sidenavC/tienda']);
  }

  Comprar() {
    if (this.producto && this.clienteId && this.clienteEmail) {
      console.log('Datos antes de realizar PUT para reducir cantidad:', {
        DistribuidorId: this.producto.DistribuidorId,
        NombreProducto: this.producto.Nombre,
      });
  
      // Reducir la cantidad de inventario del distribuidor
      this.distribuidoresService.reducirCantidadProducto(this.producto.DistribuidorId, this.producto.Nombre).subscribe(
        (response) => {
          console.log('Cantidad reducida en el inventario:', response);
  
          const emailCliente = this.clienteEmail ?? '';  // Aseguramos que no sea null
          if (!emailCliente) {
            console.error('El email del cliente es nulo o vacío.');
            alert('No se puede procesar la compra porque falta el correo electrónico del cliente.');
            return;
          }
  
          // Crear el pedido con los datos obtenidos
          const pedidoData = {
            emailCliente: emailCliente,
            nombreDispositivo: this.producto.Nombre as string,  // Asegurarse de que sea string
          };
  
          console.log('Datos para el pedido:', pedidoData);  // Verificar los datos del pedido
          
          this.pedidoService.crearPedido(pedidoData).subscribe({
            next: (pedidoResponse) => {
              console.log('Pedido creado con éxito:', pedidoResponse);
              
              // Ahora que el pedido se ha creado, generamos la factura
              const pedidoId = pedidoResponse.id;
              this.facturaService.generarFactura(pedidoId).subscribe({
                next: (facturaResponse) => {
                  console.log('Factura generada con éxito:', facturaResponse);
                  alert(`Compra del producto ${this.producto.Nombre} realizada con éxito y factura generada`);
                  this.carritoService.vaciarCarrito();
                  this.router.navigate(['/sidenavC']);
                },
                error: (error) => {
                  console.error('Error al generar la factura:', error);
                  alert('La compra se realizó con éxito, pero hubo un problema al generar la factura.');
                }
              });
            },
            error: (error) => {
              console.error('Error al crear el pedido:', error);
              alert('Hubo un problema al realizar la compra.');
            }
          });
        },
        (error) => {
          console.error('Error al reducir la cantidad del producto:', error);
          alert('Hubo un problema al realizar la compra.');
        }
      );
    } else {
      alert('No hay productos en el carrito o falta información del cliente');
    }
  }

  carritoVacio(): boolean {
    return this.producto === null;
  }
}
