const base = import.meta.env.VITE_API_BASE_URL || '';
export async function api<T=any>(path:string, options:RequestInit={}):Promise<T>{
 const res=await fetch(`${base}/api${path}`,{...options,headers:{'Content-Type':'application/json',...(options.headers||{})}});
 if(!res.ok){const body=await res.text();throw new Error(body||`Request failed: ${res.status}`);}
 return res.json();
}
