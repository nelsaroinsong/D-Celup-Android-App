import { useEffect, useMemo, useState } from 'react';
import type { FormEvent } from 'react';
import {
  addDoc,
  collection,
  deleteDoc,
  doc,
  onSnapshot,
  orderBy,
  query,
  serverTimestamp,
  updateDoc,
} from 'firebase/firestore';
import { signInWithEmailAndPassword, signOut } from 'firebase/auth';
import './App.css';
import { auth, db, isFirebaseConfigured } from './firebase';
import type { AppUser, AppUserInput, Product, ProductInput } from './types';

const USERS_COLLECTION = 'users';
const PRODUCTS_COLLECTION = 'products';

const initialUserForm: AppUserInput = {
  name: '',
  email: '',
  phone: '',
  role: 'user',
  status: 'active',
};

const initialProductForm: ProductInput = {
  name: '',
  description: '',
  category: '',
  imageUrl: '',
  price: 0,
  stock: 0,
  status: 'active',
};

function App() {
  const [activeMenu, setActiveMenu] = useState<'overview' | 'users' | 'products'>('overview');
  const [users, setUsers] = useState<AppUser[]>([]);
  const [products, setProducts] = useState<Product[]>([]);
  const [isLoadingUsers, setIsLoadingUsers] = useState(true);
  const [isLoadingProducts, setIsLoadingProducts] = useState(true);
  const [error, setError] = useState('');

  const [adminEmail, setAdminEmail] = useState('');
  const [adminPassword, setAdminPassword] = useState('');
  const [isLoggedIn, setIsLoggedIn] = useState(false);

  const [userForm, setUserForm] = useState<AppUserInput>(initialUserForm);
  const [editingUserId, setEditingUserId] = useState<string | null>(null);

  const [productForm, setProductForm] = useState<ProductInput>(initialProductForm);
  const [editingProductId, setEditingProductId] = useState<string | null>(null);

  useEffect(() => {
    if (!auth) return;

    const unsubscribeAuth = auth.onAuthStateChanged((firebaseUser) => {
      setIsLoggedIn(Boolean(firebaseUser));
    });

    return () => unsubscribeAuth();
  }, []);

  useEffect(() => {
    if (!db || !isLoggedIn) {
      setUsers([]);
      setIsLoadingUsers(false);
      return;
    }

    setIsLoadingUsers(true);
    const q = query(collection(db, USERS_COLLECTION), orderBy('createdAt', 'desc'));

    const unsubscribe = onSnapshot(
      q,
      (snapshot) => {
        const docs: AppUser[] = snapshot.docs.map((item) => {
          const data = item.data();
          return {
            id: item.id,
            uid: String(data.uid ?? ''),
            name: String(data.name ?? ''),
            email: String(data.email ?? ''),
            phone: String(data.phone ?? ''),
            role: (data.role as AppUser['role']) ?? 'user',
            status: (data.status as AppUser['status']) ?? 'active',
            createdAt: data.createdAt?.toDate?.()?.toISOString?.() ?? new Date().toISOString(),
          };
        });

        setUsers(docs);
        setIsLoadingUsers(false);
      },
      (snapshotError) => {
        setError(snapshotError.message);
        setIsLoadingUsers(false);
      }
    );

    return () => unsubscribe();
  }, [isLoggedIn]);

  useEffect(() => {
    if (!db || !isLoggedIn) {
      setProducts([]);
      setIsLoadingProducts(false);
      return;
    }

    setIsLoadingProducts(true);
    const q = query(collection(db, PRODUCTS_COLLECTION), orderBy('createdAt', 'desc'));

    const unsubscribe = onSnapshot(
      q,
      (snapshot) => {
        const docs: Product[] = snapshot.docs.map((item) => {
          const data = item.data();
          return {
            id: item.id,
            name: String(data.name ?? ''),
            description: String(data.description ?? ''),
            category: String(data.category ?? ''),
            imageUrl: String(data.imageUrl ?? ''),
            price: Number(data.price ?? 0),
            stock: Number(data.stock ?? 0),
            status: (data.status as Product['status']) ?? 'active',
            createdAt: data.createdAt?.toDate?.()?.toISOString?.() ?? new Date().toISOString(),
          };
        });

        setProducts(docs);
        setIsLoadingProducts(false);
      },
      (snapshotError) => {
        setError(snapshotError.message);
        setIsLoadingProducts(false);
      }
    );

    return () => unsubscribe();
  }, [isLoggedIn]);

  const totalUsers = useMemo(() => users.length, [users]);
  const totalProducts = useMemo(() => products.length, [products]);

  const handleAdminLogin = async (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault();
    setError('');
    if (!auth) {
      setError('Firebase belum dikonfigurasi.');
      return;
    }

    try {
      await signInWithEmailAndPassword(auth, adminEmail, adminPassword);
      setAdminPassword('');
    } catch (loginError) {
      setError((loginError as Error).message);
    }
  };

  const handleAdminLogout = async () => {
    if (!auth) return;
    await signOut(auth);
  };

  const resetUserForm = () => {
    setUserForm(initialUserForm);
    setEditingUserId(null);
  };

  const resetProductForm = () => {
    setProductForm(initialProductForm);
    setEditingProductId(null);
  };

  const handleSubmitUser = async (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault();
    setError('');
    if (!db) {
      setError('Firebase belum dikonfigurasi.');
      return;
    }

    try {
      if (editingUserId) {
        await updateDoc(doc(db, USERS_COLLECTION, editingUserId), userForm);
      } else {
        await addDoc(collection(db, USERS_COLLECTION), {
          ...userForm,
          createdAt: serverTimestamp(),
        });
      }
      resetUserForm();
    } catch (writeError) {
      setError((writeError as Error).message);
    }
  };

  const handleSubmitProduct = async (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault();
    setError('');
    if (!db) {
      setError('Firebase belum dikonfigurasi.');
      return;
    }

    const payload = {
      ...productForm,
      price: Number(productForm.price),
      stock: Number(productForm.stock),
    };

    try {
      if (editingProductId) {
        await updateDoc(doc(db, PRODUCTS_COLLECTION, editingProductId), payload);
      } else {
        await addDoc(collection(db, PRODUCTS_COLLECTION), {
          ...payload,
          createdAt: serverTimestamp(),
        });
      }
      resetProductForm();
    } catch (writeError) {
      setError((writeError as Error).message);
    }
  };

  const startEditUser = (user: AppUser) => {
    setEditingUserId(user.id);
    setUserForm({
      name: user.name,
      email: user.email,
      phone: user.phone,
      role: user.role,
      status: user.status,
    });
  };

  const startEditProduct = (product: Product) => {
    setEditingProductId(product.id);
    setProductForm({
      name: product.name,
      description: product.description,
      category: product.category,
      imageUrl: product.imageUrl,
      price: product.price,
      stock: product.stock,
      status: product.status,
    });
  };

  const handleDeleteUser = async (id: string) => {
    if (!db) {
      setError('Firebase belum dikonfigurasi.');
      return;
    }
    try {
      await deleteDoc(doc(db, USERS_COLLECTION, id));
    } catch (deleteError) {
      setError((deleteError as Error).message);
    }
  };

  const handleDeleteProduct = async (id: string) => {
    if (!db) {
      setError('Firebase belum dikonfigurasi.');
      return;
    }
    try {
      await deleteDoc(doc(db, PRODUCTS_COLLECTION, id));
    } catch (deleteError) {
      setError((deleteError as Error).message);
    }
  };

  if (!isFirebaseConfigured) {
    return (
      <main className="page center">
        <section className="card auth-card">
          <h1>DCelup Admin Web</h1>
          <p>Firebase belum diisi, jadi dashboard belum bisa tampil.</p>
          <ol>
            <li>Isi file `.env` dari Firebase Console (Web App config).</li>
            <li>Restart dev server: `npm run dev`.</li>
          </ol>
        </section>
      </main>
    );
  }

  if (!isLoggedIn) {
    return (
      <main className="page center">
        <section className="card auth-card">
          <h1>DCelup Admin Web</h1>
          <p>Masuk dengan akun admin Firebase Auth.</p>
          <form onSubmit={handleAdminLogin} className="form-grid">
            <label>
              Email
              <input
                type="email"
                value={adminEmail}
                onChange={(event) => setAdminEmail(event.target.value)}
                required
              />
            </label>
            <label>
              Password
              <input
                type="password"
                value={adminPassword}
                onChange={(event) => setAdminPassword(event.target.value)}
                required
              />
            </label>
            <button type="submit">Login</button>
          </form>
          {error && <p className="error">{error}</p>}
        </section>
      </main>
    );
  }

  return (
    <main className="page">
      <header className="card header-row">
        <div>
          <h1>DCelup Admin Dashboard</h1>
          <p>
            Total user: {totalUsers} | Total produk: {totalProducts}
          </p>
        </div>
        <button type="button" onClick={handleAdminLogout}>
          Logout
        </button>
      </header>

      <section className="card">
        <div className="button-row">
          <button type="button" className={activeMenu === 'overview' ? '' : 'secondary'} onClick={() => setActiveMenu('overview')}>
            Overview
          </button>
          <button type="button" className={activeMenu === 'users' ? '' : 'secondary'} onClick={() => setActiveMenu('users')}>
            Users
          </button>
          <button type="button" className={activeMenu === 'products' ? '' : 'secondary'} onClick={() => setActiveMenu('products')}>
            Products
          </button>
        </div>
      </section>

      {activeMenu === 'overview' && (
        <section className="card">
          <h2>Overview</h2>
          <p>Total user di Firestore: {totalUsers}</p>
          <p>Total produk: {totalProducts}</p>
          <p>
            Catatan: daftar user Firebase Authentication tidak bisa dibaca langsung dari frontend.
            Agar muncul di tabel user, simpan juga profil user ke collection <b>users</b> saat registrasi di app.
          </p>
        </section>
      )}

      {activeMenu === 'users' && (
        <>
      <section className="card">
        <h2>{editingUserId ? 'Edit User' : 'Tambah User'}</h2>
        <form className="form-grid" onSubmit={handleSubmitUser}>
          <label>
            Nama
            <input
              value={userForm.name}
              onChange={(event) => setUserForm({ ...userForm, name: event.target.value })}
              required
            />
          </label>
          <label>
            Email
            <input
              type="email"
              value={userForm.email}
              onChange={(event) => setUserForm({ ...userForm, email: event.target.value })}
              required
            />
          </label>
          <label>
            Phone
            <input
              value={userForm.phone}
              onChange={(event) => setUserForm({ ...userForm, phone: event.target.value })}
              required
            />
          </label>
          <label>
            Role
            <select
              value={userForm.role}
              onChange={(event) => setUserForm({ ...userForm, role: event.target.value as AppUser['role'] })}
            >
              <option value="user">User</option>
              <option value="premium">Premium</option>
              <option value="admin">Admin</option>
            </select>
          </label>
          <label>
            Status
            <select
              value={userForm.status}
              onChange={(event) => setUserForm({ ...userForm, status: event.target.value as AppUser['status'] })}
            >
              <option value="active">Active</option>
              <option value="inactive">Inactive</option>
            </select>
          </label>
          <div className="button-row">
            <button type="submit">{editingUserId ? 'Update User' : 'Simpan User'}</button>
            {editingUserId && (
              <button type="button" onClick={resetUserForm} className="secondary">
                Batal Edit
              </button>
            )}
          </div>
        </form>
      </section>

      <section className="card">
        <h2>Daftar User</h2>
        {isLoadingUsers ? <p>Memuat data user...</p> : null}
        {!isLoadingUsers && users.length === 0 ? <p>Belum ada data user.</p> : null}
        {error && <p className="error">{error}</p>}
        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>Nama</th>
                <th>Email</th>
                <th>UID</th>
                <th>Phone</th>
                <th>Role</th>
                <th>Status</th>
                <th>Aksi</th>
              </tr>
            </thead>
            <tbody>
              {users.map((user) => (
                <tr key={user.id}>
                  <td>{user.name}</td>
                  <td>{user.email}</td>
                  <td>{user.uid || '-'}</td>
                  <td>{user.phone}</td>
                  <td>{user.role}</td>
                  <td>{user.status}</td>
                  <td className="button-row">
                    <button type="button" onClick={() => startEditUser(user)}>
                      Edit
                    </button>
                    <button type="button" className="danger" onClick={() => handleDeleteUser(user.id)}>
                      Hapus
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </section>
      </>
      )}

      {activeMenu === 'products' && (
        <>
      <section className="card">
        <h2>{editingProductId ? 'Edit Produk' : 'Tambah Produk'}</h2>
        <form className="form-grid" onSubmit={handleSubmitProduct}>
          <label>
            Nama Produk
            <input
              value={productForm.name}
              onChange={(event) => setProductForm({ ...productForm, name: event.target.value })}
              required
            />
          </label>
          <label>
            Kategori
            <input
              value={productForm.category}
              onChange={(event) => setProductForm({ ...productForm, category: event.target.value })}
              required
            />
          </label>
          <label>
            Harga
            <input
              type="number"
              min={0}
              value={productForm.price}
              onChange={(event) => setProductForm({ ...productForm, price: Number(event.target.value) })}
              required
            />
          </label>
          <label>
            Stok
            <input
              type="number"
              min={0}
              value={productForm.stock}
              onChange={(event) => setProductForm({ ...productForm, stock: Number(event.target.value) })}
              required
            />
          </label>
          <label>
            URL Gambar
            <input
              value={productForm.imageUrl}
              onChange={(event) => setProductForm({ ...productForm, imageUrl: event.target.value })}
              placeholder="https://..."
            />
          </label>
          <label>
            Deskripsi
            <input
              value={productForm.description}
              onChange={(event) => setProductForm({ ...productForm, description: event.target.value })}
              required
            />
          </label>
          <label>
            Status
            <select
              value={productForm.status}
              onChange={(event) =>
                setProductForm({ ...productForm, status: event.target.value as Product['status'] })
              }
            >
              <option value="active">Active</option>
              <option value="inactive">Inactive</option>
            </select>
          </label>
          <div className="button-row">
            <button type="submit">{editingProductId ? 'Update Produk' : 'Simpan Produk'}</button>
            {editingProductId && (
              <button type="button" onClick={resetProductForm} className="secondary">
                Batal Edit
              </button>
            )}
          </div>
        </form>
      </section>

      <section className="card">
        <h2>Daftar Produk</h2>
        {isLoadingProducts ? <p>Memuat data produk...</p> : null}
        {!isLoadingProducts && products.length === 0 ? <p>Belum ada data produk.</p> : null}
        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>Nama</th>
                <th>Kategori</th>
                <th>Harga</th>
                <th>Stok</th>
                <th>Status</th>
                <th>Aksi</th>
              </tr>
            </thead>
            <tbody>
              {products.map((product) => (
                <tr key={product.id}>
                  <td>{product.name}</td>
                  <td>{product.category}</td>
                  <td>Rp {product.price.toLocaleString('id-ID')}</td>
                  <td>{product.stock}</td>
                  <td>{product.status}</td>
                  <td className="button-row">
                    <button type="button" onClick={() => startEditProduct(product)}>
                      Edit
                    </button>
                    <button
                      type="button"
                      className="danger"
                      onClick={() => handleDeleteProduct(product.id)}
                    >
                      Hapus
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </section>
      </>
      )}
    </main>
  );
}

export default App;
