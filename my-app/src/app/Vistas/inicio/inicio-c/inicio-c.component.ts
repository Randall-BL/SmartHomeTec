import { Component } from '@angular/core';
import { FormsModule } from "@angular/forms";
import { ActivatedRoute, Router } from "@angular/router";
import { HttpClientModule } from '@angular/common/http';
import { ClienteService } from '../../../services/cliente.service';  // Importar el ClienteService
import { AuthService } from '../../../services/auth.service';  // Importar AuthService
import * as CryptoJS from 'crypto-js';  // Importa CryptoJS

@Component({
  selector: 'app-inicio-c',
  standalone: true,
  imports: [FormsModule, HttpClientModule],
  templateUrl: './inicio-c.component.html',
  styleUrls: ['./inicio-c.component.css'],
  providers: [ClienteService]  // Asegurarse de que el servicio esté disponible
})
export class InicioCComponent {
  tipoUsuario: string = '';
  email: string = '';
  password: string = '';

  passwordVisible: boolean = false;

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private clienteService: ClienteService,  // Inyectar el ClienteService
    private authService: AuthService  // Inyectar el AuthService
  ) {
  }

  alternarVisibilidadpassword() {
    this.passwordVisible = !this.passwordVisible;
    const Entradapassword = document.getElementById('password') as HTMLInputElement;
    Entradapassword.type = this.passwordVisible ? 'text' : 'password';
  }

  backTobienvenida() {
    this.router.navigate(['']);
  }

  Enviar() {
    const camposFaltantes = [];

    if (!this.email) {
      camposFaltantes.push('Correo');
    }

    if (!this.password) camposFaltantes.push('Contraseña');

    if (camposFaltantes.length > 0) {
      alert(`Por favor, complete los siguientes campos: ${camposFaltantes.join(', ')}`);
    } else {
      // Encriptar la contraseña ingresada con MD5
      const passwordEncriptada = CryptoJS.MD5(this.password).toString();

      // Llamar al servicio para verificar el inicio de sesión
      this.clienteService.verificarCredenciales(this.email, passwordEncriptada).subscribe({
        next: (response) => {
          console.log('Inicio de sesión exitoso', response);

          // Guardar el clienteId y el email en el AuthService
          this.authService.setClienteId(response.id, response.email);


          // Redirigir a la página correspondiente en caso de éxito
          this.router.navigate(['/sidenavC']);
        },
        error: (error) => {
          if (error.status === 401) {
            alert('Contraseña incorrecta. Verifique sus credenciales.');
          } else if (error.status === 404) {
            alert('Cliente no encontrado. Verifique sus credenciales.');
          } else {
            alert('Ocurrió un error inesperado. Intente nuevamente.');
          }
          console.error('Error en el inicio de sesión', error);
        }
      });
    }
  }
}
