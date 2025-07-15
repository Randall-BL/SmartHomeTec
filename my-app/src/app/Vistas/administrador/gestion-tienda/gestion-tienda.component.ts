import { Component } from '@angular/core';
import { Router } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { HttpClientModule } from '@angular/common/http';
import { DistribuidoresService } from '../../../services/distribuidor.service';  // Asegúrate de tener el servicio correctamente configurado
import { DispositivosService } from '../../../services/dispositivos.service';  // Servicio para verificar dispositivos

@Component({
  selector: 'app-gestion-tienda',
  standalone: true,
  imports: [
    FormsModule, HttpClientModule,
  ],
  templateUrl: './gestion-tienda.component.html',
  styleUrls: ['./gestion-tienda.component.css'],
  providers: [DistribuidoresService, DispositivosService], // Inyectamos ambos servicios
})
export class GestionTiendaComponent {
  nombrep: string = '';
  nombred: string = '';
  cantidad: number | null = null;

  constructor(
    private router: Router,
    private distribuidoresService: DistribuidoresService,  // Servicio de distribuidores
    private dispositivosService: DispositivosService  // Servicio de dispositivos
  ) { }

  backToAdmin() {
    this.router.navigate(['/sidenavA']);
  }

  Enviar() {
    console.log("Formulario enviado");

    const camposFaltantes = [];

    // Validar campos faltantes
    if (!this.nombrep) camposFaltantes.push('Nombre del Dispositivo');
    if (!this.nombred) camposFaltantes.push('Nombre del Distribuidor');
    if (!this.cantidad) camposFaltantes.push('Cantidad');

    // Si hay campos faltantes, muestra una alerta
    if (camposFaltantes.length > 0) {
      alert(`Por favor, complete los siguientes campos: ${camposFaltantes.join(', ')}`);
      return;
    }

    // Verificar si el dispositivo existe
    this.dispositivosService.verificarNombre(this.nombrep).subscribe(
      (dispositivoExiste) => {
        if (dispositivoExiste && dispositivoExiste.nombre) { // Aseguramos que existe un dispositivo con el nombre
          console.log(`Dispositivo ${this.nombrep} encontrado.`);
          
          // Verificar si el distribuidor existe
          this.verificarDistribuidorYActualizar();
        } else {
          // Si el dispositivo no existe
          alert(`El dispositivo ${this.nombrep} no existe.`);
        }
      },
      (error) => {
        if (error.status === 409) {
          // El dispositivo ya existe, manejamos el conflicto como confirmación de que el dispositivo existe
          console.log(`Dispositivo ${this.nombrep} existe (409 Conflict).`);
          this.verificarDistribuidorYActualizar();
        } else {
          console.error('Error al verificar el dispositivo:', error);
          alert('Hubo un error al verificar el dispositivo.');
        }
      }
    );
  }

  verificarDistribuidorYActualizar() {
    this.distribuidoresService.verificarDistribuidorPorNombre(this.nombred).subscribe(
      distribuidor => {
        if (distribuidor) {
          // Si el distribuidor existe, actualizamos la información
          this.actualizarDistribuidor(distribuidor, this.nombrep, this.cantidad!);
        } else {
          // Si el distribuidor no existe, mostrar un mensaje de error
          alert(`El distribuidor ${this.nombred} no existe.`);
        }
      },
      error => {
        console.error('Error al verificar el distribuidor:', error);
        alert('Hubo un error al verificar el distribuidor.');
      }
    );
  }

  // Método para actualizar el distribuidor
  actualizarDistribuidor(distribuidor: any, dispositivo: string, cantidad: number) {
    // Verificar si las listas de dispositivos y cantidades existen
    if (!distribuidor.dispositivos) {
      distribuidor.dispositivos = [];
    }
    if (!distribuidor.cantidad) {
      distribuidor.cantidad = [];
    }

    // Actualizamos la lista de dispositivos y cantidades
    const index = distribuidor.dispositivos.indexOf(dispositivo);
    if (index !== -1) {
      // Si el dispositivo ya existe, actualizamos su cantidad
      distribuidor.cantidad[index] = cantidad;
    } else {
      // Si no existe, lo añadimos junto con la cantidad
      distribuidor.dispositivos.push(dispositivo);
      distribuidor.cantidad.push(cantidad);
    }

    // Realizamos el PUT para actualizar el distribuidor
    this.distribuidoresService.actualizarDistribuidor(distribuidor.id, distribuidor).subscribe(
      response => {
        alert('Distribuidor actualizado correctamente.');
        this.router.navigate(['/sidenavA']);
      },
      error => {
        console.error('Error al actualizar el distribuidor:', error);
        alert('Hubo un error al actualizar el distribuidor.');
      }
    );
  }
}
