import { Component } from '@angular/core';
import { Router } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { HttpClient, HttpClientModule } from '@angular/common/http';
import { DispositivosService } from '../../../services/dispositivos.service';

@Component({
  selector: 'app-agregar-disp',
  standalone: true,
  imports: [FormsModule, HttpClientModule],  // Aseguramos la importación del HttpClientModule
  templateUrl: './agregar-disp.component.html',
  styleUrls: ['./agregar-disp.component.css'],
  providers: [DispositivosService]  // Proporciona el servicio
})
export class AgregarDispComponent {
  nombre: string = '';
  tipo: string = '';
  numeroserie: string = '';
  marca: string = '';
  consumo: number | null = null;
  descripcion: string = ''; // Campo opcional para la descripción
  region: string = ''; // Nuevo campo para la región
  aprobado: boolean = true;

  constructor(
    private router: Router,
    private dispositivosService: DispositivosService  // Inyecta el servicio
  ) {
  }

  backToAdmin() {
    this.router.navigate(['/sidenavA']);
  }

  Enviar() {
    console.log("Formulario enviado");

    const camposFaltantes = [];

    // Validar campos faltantes
    if (!this.nombre) camposFaltantes.push('Nombre del Dispositivo');
    if (!this.tipo) camposFaltantes.push('Tipo de Dispositivo');
    if (!this.numeroserie) camposFaltantes.push('Número de serie');
    if (!this.marca) camposFaltantes.push('Marca');
    if (!this.consumo) camposFaltantes.push('Consumo');
    if (!this.region) camposFaltantes.push('Región');  // Validar campo de región
    if (!this.descripcion) camposFaltantes.push('Descripción');  // Validar campo de región

    // Si hay campos faltantes, muestra una alerta
    if (camposFaltantes.length > 0) {
      alert(`Por favor, complete los siguientes campos: ${camposFaltantes.join(', ')}`);
      return;
    }

    // Preparar datos a enviar
    const dispositivoData = {
      nombre: this.nombre,
      tipo: this.tipo,
      numeroserie: this.numeroserie.toString(),  // Convertimos numeroserie a string
      marca: this.marca,
      consumoElectrico: this.consumo,  // Cambiar "consumo" a "consumoElectrico"
      descripcion: this.descripcion || null,  // Opcional
      region: this.region,  // Agregar campo región
      aprobado: this.aprobado
    };

    // Hacer log de los datos que se van a enviar
    console.log("Datos a enviar:", dispositivoData);

    this.dispositivosService.registrarDispositivo(dispositivoData).subscribe(
      registroResponse => {
        console.log('Dispositivo registrado correctamente', registroResponse);
        alert('Registro exitoso');
        this.router.navigate(['/sidenavA']);
      },
      registroError => {
        console.error('Error al registrar el dispositivo', registroError.error);

        // Mostrar mensaje de error basado en la respuesta del servidor
        if (registroError.status === 409) {
          alert(`Error: ${registroError.error.message}`);
        } else {
          alert('Hubo un error al registrar el dispositivo. Inténtelo de nuevo.');
        }
      }
    );
  }
}
