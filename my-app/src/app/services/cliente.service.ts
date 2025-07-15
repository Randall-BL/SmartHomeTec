import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class ClienteService {
  private apiUrl = 'http://localhost:5094/api/Clientes';  // URL de tu API

  constructor(private http: HttpClient) {}

  // Método para registrar un cliente
  registrarCliente(cliente: any): Observable<any> {
    return this.http.post<any>(`${this.apiUrl}`, cliente);
  }

  // Método para verificar las credenciales del cliente (login)
  verificarCredenciales(email: string, password: string): Observable<any> {
    const loginData = { email, password };
    return this.http.post<any>(`${this.apiUrl}/login`, loginData);  // Endpoint de login en tu API
  }

  // Método para obtener los datos de un cliente por su ID
  obtenerClientePorId(clienteId: number): Observable<any> {
    return this.http.get<any>(`${this.apiUrl}/${clienteId}`);
  }

  // Método para actualizar los datos del cliente (sin cambiar el email)
  actualizarCliente(clienteId: number, cliente: any): Observable<any> {
    return this.http.put<any>(`${this.apiUrl}/${clienteId}`, cliente);
  }

  // Método para verificar si el correo ya está registrado
  verificarEmail(email: string): Observable<any> {
    const url = `${this.apiUrl}/verificarEmail?email=${email}`;
    console.log('URL para verificar email:', url);
    return this.http.get<any>(url);
  }  
}
