import { Component } from '@angular/core';
import { Router } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { HttpClient, HttpClientModule } from '@angular/common/http';
import { ClienteService } from '../../../services/cliente.service';  // Importar el servicio de cliente
import * as CryptoJS from 'crypto-js';  // Importa CryptoJS
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-registro-c',
  standalone: true,
  imports: [FormsModule, HttpClientModule, CommonModule],  // Aseguramos la importación del HttpClientModule
  templateUrl: './registro-c.component.html',
  styleUrls: ['./registro-c.component.css'],
  providers: [ClienteService]  // Aseguramos que el servicio esté disponible
})
export class RegistroCComponent {
  email: string = '';
  password: string = '';
  nombre: string = '';
  apellido1: string = '';
  apellido2: string = '';
  region: string = '';
  direcciones: string = '';
  pais: string = '';  // Campo país añadido

  passwordVisible: boolean = false;

  constructor(
    private router: Router,
    private clienteService: ClienteService,  // Inyectamos el servicio ClienteService
    private http: HttpClient
  ) {}

  alternarVisibilidadpassword() {
    this.passwordVisible = !this.passwordVisible;
    const Entradapassword = document.getElementById('password') as HTMLInputElement;
    Entradapassword.type = this.passwordVisible ? 'text' : 'password';
  }

  backTobienvenida() {
    this.router.navigate(['']);
  }

  Enviar() {
    console.log("Formulario enviado");

    const camposFaltantes = [];

    // Validar campos faltantes
    if (!this.nombre) camposFaltantes.push('Nombre');
    if (!this.apellido1) camposFaltantes.push('Primer Apellido');
    if (!this.apellido2) camposFaltantes.push('Segundo Apellido');
    if (!this.region) camposFaltantes.push('Región');
    if (!this.pais) camposFaltantes.push('País');  // Validar que el campo País esté presente
    if (!this.direcciones) camposFaltantes.push('Dirección de entrega');
    if (!this.email) camposFaltantes.push('Correo');
    if (!this.password) camposFaltantes.push('Contraseña');

    // Si hay campos faltantes, muestra una alerta
    if (camposFaltantes.length > 0) {
      alert(`Por favor, complete los siguientes campos: ${camposFaltantes.join(', ')}`);
      return;
    }

    this.clienteService.verificarEmail(this.email).subscribe(
      response => {
        // Si recibimos un 200 OK, significa que el correo no está registrado, entonces continuamos
        const passwordEncriptada = CryptoJS.MD5(this.password).toString();

        const clienteData = {
          nombre: this.nombre,
          apellidos: `${this.apellido1} ${this.apellido2}`,
          email: this.email,
          contraseña: passwordEncriptada,
          region: this.region,
          direccion: this.direcciones,
          pais: this.pais  // Enviar también el país
        };

        this.clienteService.registrarCliente(clienteData).subscribe(
          response => {
            console.log('Cliente registrado correctamente', response);
            alert('Registro exitoso');
            this.router.navigate(['']);
          },
          error => {
            console.error('Error al registrar el cliente', error);
            alert('Hubo un error al registrar el cliente');
          }
        );
      },
      error => {
        if (error.status === 409) {
          // Si el correo ya está registrado (Conflict), mostramos una alerta
          alert('Este correo ya está registrado. Por favor, utiliza otro.');
        } else {
          console.error('Error al verificar el correo electrónico', error);
          alert('Hubo un error al verificar el correo electrónico');
        }
      }
    );
  }
}
