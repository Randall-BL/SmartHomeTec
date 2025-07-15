import { Component } from '@angular/core';
import { Router } from '@angular/router';
import { HttpClient, HttpClientModule } from '@angular/common/http';
import { FormsModule } from '@angular/forms';
import { DistribuidoresService } from '../../../services/distribuidor.service';  // Importamos el servicio

@Component({
  selector: 'app-gestion-distribuidores',
  standalone: true,
  imports: [
    FormsModule, HttpClientModule
  ],
  templateUrl: './gestion-distribuidores.component.html',
  styleUrl: './gestion-distribuidores.component.css',
  providers: [DistribuidoresService]  // Añadimos el servicio como provider
})
export class GestionDistribuidoresComponent {
  cedula: string = '';
  nombre: string = '';
  region: string = '';
  cedulaRepetida: boolean = false;

  constructor(
    private router: Router,
    private distribuidoresService: DistribuidoresService,  // Inyectamos el servicio
    private http: HttpClient
  ) {}

  backToAdmin() {
    this.router.navigate(['/sidenavA']);
  }

  Enviar() {
    console.log("Formulario enviado");
      
    const camposFaltantes = [];
  
    // Validar campos faltantes
    if (!this.cedula) camposFaltantes.push('Cédula Jurídica');
    if (!this.nombre) camposFaltantes.push('Nombre');
    if (!this.region) camposFaltantes.push('Región');
  
    // Si hay campos faltantes, muestra una alerta
    if (camposFaltantes.length > 0) {
      alert(`Por favor, complete los siguientes campos: ${camposFaltantes.join(', ')}`);
      return;
    }
  
    // Revisar qué valor tiene la cédula
    console.log("Cédula enviada:", this.cedula);
  
    // Verificar si la cédula jurídica ya está registrada
    this.distribuidoresService.verificarCedula(String(this.cedula)).subscribe(  // Convertir a string
      response => {
        console.log("Respuesta de verificación de cédula", response);
        if (response.message === "La cédula jurídica ya está registrada.") {
          alert("La cédula jurídica ya está registrada. No se puede registrar el distribuidor.");
        } else {
          this.registrarDistribuidor();
        }
      },
      error => {
        console.error("Error al verificar la cédula jurídica, puede ser que ya esté registrada", error);
        alert('Hubo un error al verificar la cédula jurídica, puede ser que ya esté registrada.');
      }
    );
  }
  
  
  registrarDistribuidor() {
    const distribuidorData = {
      cedulaJuridica: String(this.cedula),
      nombre: this.nombre,
      region: this.region
    };
  
    // Log de los datos que se van a enviar
    console.log('Datos que se envían en el POST:', distribuidorData);
  
    this.distribuidoresService.registrarDistribuidor(distribuidorData).subscribe(
      response => {
        console.log('Distribuidor registrado correctamente', response);
        alert('Registro exitoso');
        this.backToAdmin();
      },
      error => {
        console.error('Error al registrar el distribuidor', error);
        alert('Hubo un error al registrar el distribuidor.');
      }
    );
  }  
}
