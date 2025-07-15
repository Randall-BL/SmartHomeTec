import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { HttpClientModule } from '@angular/common/http';
import { FormsModule } from '@angular/forms';
import { ClienteService } from '../../../services/cliente.service';
import { AuthService } from '../../../services/auth.service';

@Component({
  selector: 'app-gestion-perfil',
  standalone: true,
  imports: [FormsModule, HttpClientModule],
  templateUrl: './gestion-perfil.component.html',
  styleUrls: ['./gestion-perfil.component.css'],
  providers: [ClienteService]
})
export class GestionPerfilComponent implements OnInit {
  clienteId: number | null = null;
  email: string = '';
  nombre: string = '';
  apellido1: string = '';
  apellido2: string = '';
  region: string = '';
  pais: string = ''; // Agregamos el campo pais
  direcciones: string = '';

  constructor(
    private router: Router,
    private clienteService: ClienteService,
    private authService: AuthService  // Inyectamos AuthService
  ) {}

  ngOnInit(): void {
    // Obtener el clienteId desde AuthService
    this.clienteId = this.authService.getClienteId();

    // Si no hay clienteId, redirigir al inicio de sesión
    if (this.clienteId === null) {
      alert("Error al obtener el ID del cliente. Por favor, inicie sesión nuevamente.");
      this.router.navigate(['/inicio-C/tipo1']);
    } else {
      // Cargar los datos del cliente
      this.clienteService.obtenerClientePorId(this.clienteId).subscribe(cliente => {
        this.nombre = cliente.nombre;
        this.apellido1 = cliente.apellidos?.split(' ')[0] || '';
        this.apellido2 = cliente.apellidos?.split(' ')[1] || '';
        this.region = cliente.region;
        this.pais = cliente.pais; // Cargar el país
        this.direcciones = cliente.direccion;
        this.email = cliente.email;  // Este campo estará deshabilitado
      });
    }
  }

  backToCliente() {
    this.router.navigate(['/sidenavC']);
  }

  Enviar() {
    const camposFaltantes = [];

    if (!this.nombre) camposFaltantes.push('Nombre');
    if (!this.apellido1) camposFaltantes.push('Primer Apellido');
    if (!this.apellido2) camposFaltantes.push('Segundo Apellido');
    if (!this.region) camposFaltantes.push('Región');
    if (!this.pais) camposFaltantes.push('País'); // Validar el campo país
    if (!this.direcciones) camposFaltantes.push('Dirección de entrega');

    if (camposFaltantes.length > 0) {
      alert(`Por favor, complete los siguientes campos: ${camposFaltantes.join(', ')}`);
      return;
    }

    const clienteEditado = {
      nombre: this.nombre,
      apellidos: `${this.apellido1} ${this.apellido2}`,
      region: this.region,
      pais: this.pais,  // Asegurarse de incluir el campo pais
      direccion: this.direcciones
    };

    this.clienteService.actualizarCliente(this.clienteId!, clienteEditado).subscribe(() => {
      alert('Perfil actualizado exitosamente');
      this.backToCliente();
    }, (error) => {
      console.error('Error actualizando el perfil:', error);
      alert('Ocurrió un error al actualizar el perfil.');
    });
  }
}
