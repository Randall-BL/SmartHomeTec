import { Component } from '@angular/core';
import { FormsModule } from "@angular/forms";
import { Router } from "@angular/router";
import { HttpClientModule } from '@angular/common/http';
import { AdminService } from '../../../services/admin.service';  // Importa el AdminService

@Component({
  selector: 'app-inicio-admin',
  standalone: true,
  imports: [FormsModule, HttpClientModule],
  templateUrl: './inicio-a.component.html',  // Asegúrate de que el HTML está correctamente referenciado
  styleUrls: ['./inicio-a.component.css'],   // Asegúrate de que el CSS está correctamente referenciado
  providers: [AdminService]  // Proporciona el servicio
})
export class InicioAComponent {
  email: string = '';
  password: string = '';
  passwordVisible: boolean = false;

  constructor(
    private router: Router,
    private adminService: AdminService  // Inyectar el AdminService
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
    const camposFaltantes = [];

    if (!this.email) {
      camposFaltantes.push('Correo');
    }

    if (!this.password) {
      camposFaltantes.push('Contraseña');
    }

    if (camposFaltantes.length > 0) {
      alert(`Por favor, complete los siguientes campos: ${camposFaltantes.join(', ')}`);
    } else {
      // Llamar al servicio para verificar el inicio de sesión del administrador
      this.adminService.verificarCredenciales(this.email, this.password).subscribe({
        next: (response: any) => {
          console.log('Inicio de sesión exitoso', response);
          // Aquí puedes almacenar información del administrador si es necesario
          this.router.navigate(['/sidenavA/dashboard']);  // Redirige a la página de administración
        },
        error: (error: any) => {
          console.error('Error en el inicio de sesión', error);
          alert('Correo o contraseña incorrectos. Verifique sus credenciales.');
        }
      });
    }
  }
}
