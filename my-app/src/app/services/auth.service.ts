import { Injectable } from '@angular/core';

@Injectable({
  providedIn: 'root'
})
export class AuthService {
  private clienteId: number | null = null;  // Almacena el ID del cliente logueado
  private clienteEmail: string | null = null;  // Almacena el email del cliente logueado

  // Método para establecer el ID del cliente y su email
  setClienteId(id: number, email: string) {
    this.clienteId = id;
    this.clienteEmail = email;
    console.log('ID del cliente guardado en AuthService:', this.clienteId);
    console.log('Email del cliente guardado en AuthService:', this.clienteEmail);
  }

  // Método para obtener el ID del cliente logueado
  getClienteId(): number | null {
    console.log('ID del cliente recuperado:', this.clienteId);
    return this.clienteId;
  }

  // Método para obtener el email del cliente logueado
  getClienteEmail(): string | null {
    console.log('Email del cliente recuperado:', this.clienteEmail);
    return this.clienteEmail;
  }

  // Método para limpiar la sesión (cerrar sesión)
  clearSession() {
    this.clienteId = null;
    this.clienteEmail = null;
    console.log('Sesión de cliente cerrada, ID y Email ahora son:', this.clienteId, this.clienteEmail);
  }
}
