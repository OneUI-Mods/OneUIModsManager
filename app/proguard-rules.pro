# ==============================================================================
# OneUIModsManager R8 最適化ルール
# ==============================================================================

# 積極的なインライン化・アクセス最適化・内部パッケージ集約を有効化
-optimizationpasses 5
-allowaccessmodification
-repackageclasses 'o'

# 外部から名前で利用されるプロバイダーとバインダーの受け渡しを保持する。
-keep,allowoptimization class rikka.shizuku.ShizukuProvider {
    public <init>();
}
-keep,allowoptimization class moe.shizuku.api.BinderContainer {
    public static final android.os.Parcelable$Creator CREATOR;
}
# 利用する AIDL のインターフェースとスタブの名前を維持する。未使用の実装は削除できる。
-keepnames interface moe.shizuku.server.I* extends android.os.IInterface
-keepnames class moe.shizuku.server.I*$Stub extends android.os.Binder

# プロセス起動はリフレクションで呼び出すため、引数の型とメソッド名を固定する。
-keepclassmembers class rikka.shizuku.Shizuku {
    private static rikka.shizuku.ShizukuRemoteProcess newProcess(java.lang.String[],java.lang.String[],java.lang.String);
}
