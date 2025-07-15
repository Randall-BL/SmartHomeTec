import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root',
})
export class DistribuidoresService {
  private apiUrl = 'http://localhost:5094/api/Distribuidores'; // Cambiar según tu configuración

  constructor(private http: HttpClient) {}

  // Método para registrar un distribuidor
  registrarDistribuidor(distribuidor: any): Observable<any> {
    const headers = new HttpHeaders({
      'Content-Type': 'application/json',
    });
    return this.http.post<any>(`${this.apiUrl}`, distribuidor, { headers });
  }

  // Método para verificar si la cédula jurídica ya está registrada
  verificarCedula(cedula: string): Observable<any> {
    const url = `${this.apiUrl}/verificarCedula?cedula=${encodeURIComponent(cedula)}`;
    return this.http.get<any>(url);
  }

  // Método para verificar si un distribuidor existe por nombre
  verificarDistribuidorPorNombre(nombre: string): Observable<any> {
    const url = `${this.apiUrl}/verificarNombre?nombre=${encodeURIComponent(nombre)}`;
    return this.http.get<any>(url);
  }

  // Método para actualizar un distribuidor existente
  actualizarDistribuidor(id: number, distribuidor: any): Observable<any> {
    const headers = new HttpHeaders({
      'Content-Type': 'application/json',
    });
    return this.http.put<any>(`${this.apiUrl}/${id}`, distribuidor, { headers });
  }

  // Método para obtener los distribuidores con productos y cantidades
  getDistribuidoresConProductos(): Observable<any[]> {
    const url = `${this.apiUrl}/productos`;  // Este endpoint debería estar configurado en tu API
    return this.http.get<any[]>(url);
  }

  // Método para obtener la cantidad de un dispositivo específico de un distribuidor
  obtenerCantidadDispositivo(distribuidorId: number, dispositivo: string): Observable<number | null> {
    const url = `${this.apiUrl}/${distribuidorId}`;

    return new Observable(observer => {
      this.http.get<any>(url).subscribe(
        distribuidor => {
          const dispositivos = distribuidor.dispositivos || [];
          const cantidades = distribuidor.cantidad || [];

          // Buscar el índice del dispositivo
          const index = dispositivos.indexOf(dispositivo);

          if (index !== -1 && cantidades[index] !== undefined) {
            observer.next(cantidades[index]);  // Devolver la cantidad
          } else {
            observer.next(null);  // Devolver null si no se encuentra el dispositivo
          }

          observer.complete();
        },
        error => {
          observer.error(error);
        }
      );
    });
  }

  // Método para reducir la cantidad de un producto de un distribuidor
  reducirCantidadProducto(distribuidorId: number, nombreProducto: string): Observable<any> {
    const url = `${this.apiUrl}/reducirCantidad/${distribuidorId}/${encodeURIComponent(nombreProducto)}`;
    
    console.log('URL para reducir la cantidad:', url);  // Verificar la URL del PUT
    return this.http.put<any>(url, {});
  }
}
