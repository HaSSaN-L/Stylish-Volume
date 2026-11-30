package app.volumestyles;
import android.content.*;
import android.database.*;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import android.provider.OpenableColumns;
import java.io.*;
/** Grants selected share targets read access to one generated report, never other app files. */
public final class LogShareProvider extends ContentProvider {
 @Override public boolean onCreate(){return true;}
 private File file(Uri uri){if(!"content".equals(uri.getScheme())||!(getContext().getPackageName()+".logs").equals(uri.getAuthority())||uri.getPathSegments().size()!=1||uri.getQuery()!=null||!DiagnosticStore.shareName(uri.getLastPathSegment()))throw new IllegalArgumentException("Invalid diagnostic report URI");return new File(new File(getContext().getCacheDir(),"shared-logs"),uri.getLastPathSegment());}
 @Override public String getType(Uri uri){file(uri);return "text/plain";}
 @Override public ParcelFileDescriptor openFile(Uri uri,String mode)throws FileNotFoundException{if(!DiagnosticStore.readOnly(mode))throw new FileNotFoundException("Reports are read-only");return ParcelFileDescriptor.open(file(uri),ParcelFileDescriptor.MODE_READ_ONLY);}
 @Override public Cursor query(Uri uri,String[] projection,String selection,String[] args,String order){File file=file(uri);String[] columns=projection==null?new String[]{OpenableColumns.DISPLAY_NAME,OpenableColumns.SIZE}:projection;MatrixCursor cursor=new MatrixCursor(columns,1);if(file.isFile()){Object[] values=new Object[columns.length];for(int i=0;i<columns.length;i++)values[i]=OpenableColumns.DISPLAY_NAME.equals(columns[i])?file.getName():OpenableColumns.SIZE.equals(columns[i])?file.length():null;cursor.addRow(values);}return cursor;}
 @Override public Uri insert(Uri uri,ContentValues values){throw new UnsupportedOperationException("Read-only");}
 @Override public int update(Uri uri,ContentValues values,String where,String[] args){throw new UnsupportedOperationException("Read-only");}
 @Override public int delete(Uri uri,String where,String[] args){throw new UnsupportedOperationException("Read-only");}
}
