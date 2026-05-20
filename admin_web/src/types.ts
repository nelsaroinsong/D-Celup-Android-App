export type AppUser = {
  id: string;
  uid?: string;
  name: string;
  email: string;
  phone: string;
  role: 'user' | 'premium' | 'admin';
  status: 'active' | 'inactive';
  createdAt: string;
};

export type AppUserInput = Omit<AppUser, 'id' | 'createdAt'>;

export type Product = {
  id: string;
  name: string;
  description: string;
  category: string;
  imageUrl: string;
  price: number;
  stock: number;
  status: 'active' | 'inactive';
  createdAt: string;
};

export type ProductInput = Omit<Product, 'id' | 'createdAt'>;
