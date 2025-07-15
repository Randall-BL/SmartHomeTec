import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class AdminService {
  private apiUrl = 'http://localhost:5094/api/Administradores';  // Cambia por la URL de tu API

  constructor(private http: HttpClient) {}

  // Método para verificar las credenciales del administrador
  verificarCredenciales(email: string, password: string): Observable<any> {
    const loginData = { email, password };
    return this.http.post<any>(`${this.apiUrl}/login`, loginData); // Ruta de login en la API
  }
}
