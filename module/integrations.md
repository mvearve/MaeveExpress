# Integrations

Bagian ini mengurus koneksi MaeveExpress ke plugin tambahan. Semua integrasi di bawah bersifat opsional: server tetap bisa menjalankan MaeveExpress tanpa memasang keenam plugin tersebut.

## Integrasi yang tersedia

1. **Vault** — akses provider economy yang terdaftar melalui Vault. Bisa mengambil saldo, deposit, withdraw, dan format mata uang.
2. **PlaceholderAPI** — memproses placeholder dari PlaceholderAPI dengan konteks player.
3. **LuckPerms** — mengecek permission dan mengambil primary group secara asynchronous.
4. **PacketEvents** — mengambil instance API PacketEvents ketika sudah aktif.
5. **ProtocolLib** — mengambil ProtocolManager ketika ProtocolLib aktif.
6. **WorldGuard** — mengecek izin build dan mengambil ID region di lokasi tertentu.

## Cara pakai

Nggak perlu bikin class hook sendiri di plugin yang memakai MaeveExpress. Ambil API seperti biasa di onEnable():

```java
private MaeveExpressAPI maeve;

@Override
public void onEnable() {
    maeve = MaeveExpressAPI.get().orElseThrow(
        () -> new IllegalStateException("MaeveExpress tidak tersedia")
    );
}
```

Contoh penggunaan:

```java
// PlaceholderAPI
maeve.integrations().placeholderAPI()
    .filter(PlaceholderAPIHook::isEnabled)
    .ifPresent(hook -> player.sendMessage(
        hook.parse(player, "Rank: %luckperms_primary_group_name%")
    ));

// Vault
maeve.integrations().vault()
    .flatMap(VaultHook::economy)
    .ifPresent(economy -> {
        double balance = economy.balance(player);
        getLogger().info("Balance: " + economy.format(balance));
    });

// LuckPerms (hasilnya asynchronous)
maeve.integrations().luckPerms().ifPresent(hook ->
    hook.hasPermission(player.getUniqueId(), "example.admin")
        .thenAccept(allowed -> getLogger().info("Admin permission: " + allowed))
);

// WorldGuard
maeve.integrations().worldGuard().ifPresent(hook -> {
    boolean canBuild = hook.canBuild(player, player.getLocation());
    Set<String> regionIds = hook.regionsAt(player.getLocation());
});
```

PacketEvents dan ProtocolLib juga dapat diakses lewat hook masing-masing. Keduanya menyediakan Optional berisi object API library. Consumer yang ingin memakai tipe khusus dari library tersebut perlu menambahkan dependency library itu sendiri sebagai compileOnly.

## Yang perlu diingat

- Cek isEnabled() sebelum memakai hook.
- vault().economy() bisa kosong walaupun Vault aktif. Artinya belum ada provider economy yang mendaftar.
- Operasi LuckPerms mengembalikan CompletableFuture; jangan memanggil join() di main thread server.
- API PacketEvents dan ProtocolLib dikembalikan sebagai Object agar API MaeveExpress tidak memaksa consumer memasang keduanya.
- Jangan memakai hook setelah plugin dependency dinonaktifkan.
- Hook dibersihkan otomatis saat dependency atau MaeveExpress dimatikan.
- Semua dependency tetap compileOnly dan tidak dimasukkan ke dalam JAR MaeveExpress.

## Dependency opsional

MaeveExpress mendeklarasikan softdepend untuk Vault, PlaceholderAPI, LuckPerms, ProtocolLib, packetevents, dan WorldGuard. Paper mengatur urutan load jika plugin tersebut ada, tetapi startup MaeveExpress tetap berjalan ketika salah satunya tidak dipasang.

## Status 0.4.0

Enam adapter bawaan sudah tersedia melalui MaeveExpressAPI.integrations(). Pengujian live di Paper server tetap menjadi tugas MaeveLab; build yang berhasil belum berarti seluruh perilaku sudah lolos pengujian server.
