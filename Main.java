package local.inkstrip;
import android.app.*;
import android.bluetooth.*;
import android.graphics.*;
import android.os.*;
import android.view.*;
import android.widget.*;
import android.text.*;
import java.util.*;
import java.io.*;

public class Main extends Activity {
 final PrinterDriver driver=new D30();
 LinearLayout sideRow,alignRow;
 ScrollView scroll;
 LinearLayout root,footer,historyPage;
 LinearLayout panel;
 EditText input;
 Spinner face,edge;
 int side,align;
 Button printer;
 android.content.SharedPreferences prefs;
 final int ink=0xff103936, mint=0xffdeeee8, yellow=0xffffe464, paper=0xfff4f6f3;
 android.graphics.drawable.GradientDrawable fill(int color,int radius){
  android.graphics.drawable.GradientDrawable d=new android.graphics.drawable.GradientDrawable();
  d.setColor(color);d.setCornerRadius(dp(radius));return d;
 }
 Button action(String label,int color){
  Button b=new Button(this);b.setAllCaps(false);b.setText(label);b.setTextColor(ink);
  b.setTextSize(15);b.setTypeface(Typeface.DEFAULT_BOLD);b.setStateListAnimator(null);
  b.setBackground(new android.graphics.drawable.RippleDrawable(android.content.res.ColorStateList.valueOf(0x22000000),fill(color,15),null));
  b.setPadding(dp(10),0,dp(10),0);return b;
 }
 void segments(boolean alignment,String... options){
  LinearLayout row=new LinearLayout(this); row.setBackground(fill(0xffe4ebe7,15));
  int inset=dp(3);row.setPadding(inset,inset,inset,inset);panel.addView(row,-1,dp(54));
  for(int i=0;i<options.length;i++){
   Button item=action(options[i],0);final int index=i;
   row.addView(item,new LinearLayout.LayoutParams(0,-1,1));
   item.setOnClickListener(v->{
    if(alignment)align=index;else side=index;
    paintSelection(row,index);render();
   });
  }
  if(alignment)alignRow=row;else sideRow=row;
  paintSelection(row,alignment?align:side);
 }
 void paintSelection(LinearLayout row,int index){
  for(int i=0;i<row.getChildCount();i++){
   Button item=(Button)row.getChildAt(i);
   item.setSelected(i==index);item.setBackground(fill(i==index?ink:0,12));
   item.setTextColor(i==index?-1:ink);
  }
 }
 void showPrinter(){
  printer.setText(prefs.getString("name","Select printer")+"  ▾");
 }

 Typeface[] fonts;
 Typeface symbols;
 Button picker;
 int selected;
 String[] names="None Coffee Heart Star Bolt House Music Scissors Check Box Tools Plug Battery Key Car Bike Camera Book Pen Folder Tag Shirt Baby Paw Cat Dog Fish Leaf Tree Sun Moon Snow Fire Water Apple Carrot Bread Pizza Wine Cake Medical Warning Lock Wifi Phone Computer Game Gift Trash Recycle Brush Hammer Gear Lightbulb Clock Calendar Map Plane Truck Bed Kitchen".split(" ");
 String[] codes="0 f0f4 f004 f005 f0e7 f015 f001 f0c4 f00c f466 f7d9 f1e6 f240 f084 f1b9 f206 f030 f02d f304 f07b f02b f553 f77c f1b0 f6be f6d3 f578 f06c f1bb f185 f186 f2dc f06d f043 f5d1 f787 f7ec f818 f4e3 f1fd f479 f071 f023 f1eb f095 f108 f11b f06b f1f8 f1b8 f1fc f6e3 f013 f0eb f017 f073 f279 f072 f0d1 f236 f2e7".split(" ");
 String symbol(int i){return i==0?"":String.valueOf((char)Integer.parseInt(codes[i],16));}
 Typeface load(String name){return Typeface.createFromAsset(getAssets(),name+".ttf");}
 void pick(){
  GridView grid=new GridView(this);grid.setNumColumns(4);
  AlertDialog d=new AlertDialog.Builder(this).setTitle("Choose an icon").setView(grid).create();
  grid.setAdapter(new BaseAdapter(){
   public int getCount(){return names.length;}
   public Object getItem(int i){return names[i];}
   public long getItemId(int i){return i;}
   public View getView(int i,View old,ViewGroup parent){
    LinearLayout box=new LinearLayout(Main.this);box.setOrientation(1);
    box.setPadding(0,dp(10),0,dp(10));
    if(i==selected)box.setBackgroundColor(0xffd4e6dd);
    TextView mark=new TextView(Main.this);mark.setGravity(Gravity.CENTER);
    if(i>0)mark.setTypeface(symbols);
    mark.setText(i==0?"×":symbol(i));mark.setTextSize(25);box.addView(mark,-1,dp(40));
    TextView caption=new TextView(Main.this);caption.setGravity(Gravity.CENTER);
    caption.setText(names[i]);caption.setTextSize(11);box.addView(caption);
    return box;
   }
  });
  grid.setOnItemClickListener((parent,v,i,id)->{selected=i;picker.setText("Choose icon  ·  "+names[i]+"   ▾");render();d.dismiss();});
  d.show();
 }
 public void onSaveInstanceState(Bundle state){state.putBoolean("showingSaved",showingSaved);state.putBoolean("historyPage",historyPage!=null);state.putInt("icon",selected);state.putInt("side",side);state.putInt("align",align);super.onSaveInstanceState(state);}
 ImageView preview;
 Button print,bookmark;
 boolean showingSaved;
 History.Saved saved;
 History currentDesign(){
  return new History(input.getText().toString(),selected,side,align,
      face.getSelectedItemPosition(),edge.getSelectedItemPosition(),System.currentTimeMillis());
 }
 void updateBookmark(History design){
  boolean marked=saved.contains(design);
  bookmark.setTextColor(marked?yellow:-1);
  bookmark.setText(marked?"\uf02e":"\uf0c7");
  String hint=marked?"Remove from saved labels":"Save label";
  bookmark.setContentDescription(hint);bookmark.setTooltipText(hint);
  bookmark.setEnabled(print.isEnabled());bookmark.setAlpha(print.getAlpha());
 }
 void saveDesign(History design,boolean remove){
  if(remove)saved.remove(design);else saved.add(design);
  prefs.edit().putString("saved-v1",saved.encode()).apply();
  updateBookmark(currentDesign());
  Toast.makeText(this,remove?"Removed from saved labels":"Label saved",Toast.LENGTH_SHORT).show();
 }
 void toggleBookmark(){
  History design=currentDesign();
  if(!saved.contains(design)){saveDesign(design,false);return;}
  new AlertDialog.Builder(this).setMessage("Remove this saved label? The editor and print history will stay unchanged.")
   .setNegativeButton("Cancel",null).setPositiveButton("Remove",(d,i)->saveDesign(design,true)).show();
 }
 TextView status;
 Bitmap label;
 int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
 TextView title(String s,int size){
  TextView t=new TextView(this); t.setText(s); t.setTextSize(size);
  t.setTextColor(0xff153c38); t.setTypeface(Typeface.DEFAULT_BOLD);
  t.setPadding(0,dp(12),0,dp(6)); panel.addView(t);return t;
 }
 LinearLayout pair;
 Spinner choices(String heading,String... names){
  LinearLayout cell=new LinearLayout(this);cell.setOrientation(1);
  LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);
  if(heading.equals("Border"))lp.leftMargin=dp(10);
  pair.addView(cell,lp);
  TextView caption=title(heading,14);panel.removeView(caption);cell.addView(caption);
  Spinner s=new Spinner(this);
  ArrayAdapter<String> a=new ArrayAdapter<String>(this,android.R.layout.simple_spinner_item,names){
   View style(View v,int i){if(heading.equals("Typeface"))((TextView)v).setTypeface(fonts[i]);return v;}
   public View getView(int i,View v,ViewGroup g){return style(super.getView(i,v,g),i);}
   public View getDropDownView(int i,View v,ViewGroup g){return style(super.getDropDownView(i,v,g),i);}
  };
  a.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
  s.setAdapter(a); s.setId(heading.equals("Border")?102:101);
  s.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener(){
   public void onNothingSelected(AdapterView<?> v){}
   public void onItemSelected(AdapterView<?> v,View x,int i,long id){render();}
  });
  cell.setBackgroundColor(paper);LinearLayout field=new LinearLayout(this);field.setBackground(fill(-1,14));cell.addView(field,-1,dp(50));field.addView(s,-1,-1);return s;
 }
 public void onCreate(Bundle b){
  super.onCreate(b);
  prefs=getSharedPreferences("printer",MODE_PRIVATE);
  saved=new History.Saved(prefs.getString("saved-v1",""));
  side=b==null?0:b.getInt("side");align=b==null?1:b.getInt("align",1);
  getWindow().setStatusBarColor(paper);getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
  getWindow().setNavigationBarColor(ink);
  root=new LinearLayout(this);root.setOrientation(1);root.setBackgroundColor(paper);
  scroll=new ScrollView(this);panel=new LinearLayout(this);panel.setOrientation(1);
  int m=dp(16);panel.setPadding(m,dp(8),m,m);
  scroll.addView(panel);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));setContentView(root);
  LinearLayout header=new LinearLayout(this);header.setGravity(Gravity.CENTER_VERTICAL);
  header.setPadding(dp(10),0,m,0);
  root.addView(header,0,new LinearLayout.LayoutParams(-1,dp(62)));
  symbols=load("icons");
  Button menu=action("\uf0c9",paper);
  menu.setTypeface(symbols);menu.setTextSize(21);menu.setContentDescription("Open menu");
  menu.setOnClickListener(v->openDrawer());header.addView(menu,dp(48),dp(48));
  TextView brand=title("Inkstrip",23);panel.removeView(brand);brand.setPadding(dp(6),0,0,0);
  header.addView(brand,new LinearLayout.LayoutParams(0,-2,1));
  printer=action("",mint);printer.setMaxWidth(dp(144));printer.setSingleLine();printer.setEllipsize(TextUtils.TruncateAt.END);
  printer.setOnClickListener(v->choose(false));showPrinter();header.addView(printer,-2,dp(48));
  LinearLayout stage=new LinearLayout(this);stage.setOrientation(1);stage.setBackground(fill(ink,22));
  stage.setPadding(m,dp(12),m,m);panel.addView(stage,-1,-2);
  TextView meta=new TextView(this);meta.setText(driver.description()+"     /     1 label");meta.setTextColor(yellow);
  meta.setTextSize(13);meta.setTypeface(Typeface.DEFAULT_BOLD);stage.addView(meta,-1,dp(28));
  preview=new ImageView(this);preview.setAdjustViewBounds(true);preview.setMaxHeight(dp(130));
  stage.addView(preview,-1,-2);
  title("Label text",14);
  input=new EditText(this);input.setId(99);input.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_FLAG_MULTI_LINE);
  input.setMinLines(2);input.setMaxLines(4);input.setFilters(new InputFilter[]{new InputFilter.LengthFilter(240)});input.setText("Hello World");input.setSelectAllOnFocus(true);
  input.setTextColor(ink);input.setBackground(fill(-1,15));input.setPadding(m,dp(10),m,dp(10));input.setHint("Enter up to three lines");panel.addView(input,-1,-2);
  selected=b==null?0:b.getInt("icon");
  title("Text alignment",14);segments(true,"Left","Center","Right");
  title("Icon",14);
  picker=action("Choose icon  ·  "+names[selected]+"   ▾",-1);
  picker.setOnClickListener(v->pick());panel.addView(picker,-1,dp(48));
  fonts=new Typeface[]{Typeface.DEFAULT_BOLD,Typeface.SANS_SERIF,Typeface.SERIF,Typeface.MONOSPACE,
   Typeface.create("sans-serif-condensed",0),Typeface.create("serif",2),
   load("anton"),load("bebasneue"),load("abrilfatface"),load("lobster"),load("pacifico")};
  title("Icon position",14);segments(false,"Left","Right");
  pair=new LinearLayout(this);panel.addView(pair,-1,-2);
  face=choices("Typeface","Sans bold","Sans","Serif","Monospace","Condensed","Serif italic","Anton","Bebas Neue","Abril Fatface","Lobster","Pacifico");
  edge=choices("Border","None","Rounded","Square","Double");
  footer=new LinearLayout(this);footer.setOrientation(1);footer.setBackgroundColor(ink);
  footer.setPadding(m,dp(10),m,dp(12));root.addView(footer,-1,-2);
  status=new TextView(this);status.setTextColor(-1);status.setGravity(Gravity.CENTER);
  status.setPadding(0,0,0,dp(8));status.setVisibility(View.GONE);footer.addView(status,-1,-2);
  print=action("Print label",yellow);print.setTextSize(17);LinearLayout actions=new LinearLayout(this);
  footer.addView(actions,-1,dp(52));
  actions.addView(print,new LinearLayout.LayoutParams(0,-1,1));
  bookmark=action("",0xff285650);bookmark.setTypeface(symbols);bookmark.setTextSize(21);
  LinearLayout.LayoutParams size=new LinearLayout.LayoutParams(dp(52),-1);size.leftMargin=dp(10);
  actions.addView(bookmark,size);bookmark.setOnClickListener(v->toggleBookmark());
  print.setOnClickListener(v->choose(true));
  input.addTextChangedListener(new TextWatcher(){
   public void beforeTextChanged(CharSequence t,int a,int b,int c){}
   public void onTextChanged(CharSequence t,int a,int b,int c){}
   public void afterTextChanged(Editable e){render();}
  });render();
  if(b!=null&&b.getBoolean("historyPage"))library(b.getBoolean("showingSaved"));
 }
 void render(){
  if(edge==null)return;
  History design=currentDesign();
  drawLabel(design,true);
  updateBookmark(design);
 }
 Bitmap drawLabel(History design,boolean editing){
  int selected=design.icon,side=design.side,align=design.align;
  int w=driver.width(),h=driver.height();
  Bitmap label=Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888);
  Canvas c=new Canvas(label);c.scale(w/400f,h/96f);c.drawColor(-1);Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
  int border=design.border;
  if(border>0){
   p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(3);
   int r=border==1?15:0;c.drawRoundRect(23,10,382,86,r,r,p);
   if(border==3)c.drawRect(29,16,376,80,p);
  }
  p.setStyle(Paint.Style.FILL);
  String text=design.text.trim();
  String[] lines=text.split("\n",-1);
  String glyph=symbol(selected);
  Rect mark=new Rect();
  p.setTypeface(symbols);
  for(int size=56;size>0;size--){
   p.setTextSize(size);p.getTextBounds(glyph,0,glyph.length(),mark);
   if(mark.height()<=46&&mark.width()<=54)break;
  }
  Paint iconPaint=new Paint(p);
  p.setTypeface(fonts[design.font]);
  Placement layout=new Placement(side==1,mark.width());
  Rect[] boxes=new Rect[lines.length];
  int width=0, height=0;
  boolean fits=false;
  if(lines.length<=3)for(int size=72;size>=10;size--){
   width=0;height=4*(lines.length-1);
   p.setTextSize(size);
   for(int j=0;j<lines.length;j++){
    Rect box=boxes[j]=new Rect();
    p.getTextBounds(lines[j],0,lines[j].length(),box);
    if(box.isEmpty())box.set(0,-size/2,0,0);
    height+=box.height();width=Math.max(width,box.width());
   }
   if(width<=layout.available&&height<=50){fits=true;break;}
  }
  if(fits){
   c.drawText(glyph,layout.iconX-mark.left,48-mark.exactCenterY(),iconPaint);
   float top=48-height/2f;
   for(int j=0;j<lines.length;j++){
    Rect box=boxes[j];
    c.drawText(lines[j],layout.lineX(align,box.width())-box.left,top-box.top,p);
    top+=box.height()+4;
   }
  }
  if(editing)input.setError(fits?null:lines.length>3?"Use up to three lines":"Shorten the text or add a line break");
  int[] pixels=new int[w*h];label.getPixels(pixels,0,w,0,0,w,h);
  for(int k=0;k<pixels.length;k++)pixels[k]=Color.green(pixels[k])<155?Color.BLACK:-1;
  label.setPixels(pixels,0,w,0,0,w,h);
  Bitmap paper=Bitmap.createBitmap(w,driver.paperHeight(),Bitmap.Config.ARGB_8888);
  Canvas paperCanvas=new Canvas(paper);paperCanvas.drawColor(-1);paperCanvas.drawBitmap(label,0,(driver.paperHeight()-h)/2,null);
  if(!editing)return paper;
  this.label=label;
  preview.setImageBitmap(paper);
  print.setEnabled(fits&&(!text.isEmpty()||selected>0));print.setAlpha(print.isEnabled()?1f:0.5f);
  return paper;
 }
 public void onRequestPermissionsResult(int code,String[] perms,int[] results){
  if(results.length>0&&results[0]==0)choose(code==1);else notice("Nearby devices permission is needed to print.");
 }
 void notice(String message){status.setVisibility(View.VISIBLE);status.setText(message);}
 void choose(boolean printing){
  String perm="android.permission.BLUETOOTH_CONNECT";
  if(Build.VERSION.SDK_INT>=31&&checkSelfPermission(perm)!=0){requestPermissions(new String[]{perm},printing?1:2);return;}
  BluetoothAdapter a=BluetoothAdapter.getDefaultAdapter();
  if(a==null||!a.isEnabled()){notice("Enable Bluetooth first.");return;}
  ArrayList<BluetoothDevice> devices=new ArrayList<>(a.getBondedDevices());
  if(printing){
   String saved=prefs.getString("address","");
   for(BluetoothDevice d:devices)if(saved.equals(d.getAddress())){send(d,label);return;}
  }
  if(devices.isEmpty()){notice("Pair your printer in Android Bluetooth settings first.");startActivity(new android.content.Intent(android.provider.Settings.ACTION_BLUETOOTH_SETTINGS));return;}
  String[] names=new String[devices.size()];
  for(int i=0;i<names.length;i++)names[i]=devices.get(i).getName()+"  "+devices.get(i).getAddress();
  new AlertDialog.Builder(this).setTitle(printing?"Select printer to print":"Choose printer").setItems(names,(dialog,index)->{
   BluetoothDevice d=devices.get(index);
   prefs.edit().putString("address",d.getAddress()).putString("name",d.getName()==null?d.getAddress():d.getName()).apply();
   showPrinter();
   if(printing)send(d,label);else notice("Printer saved");
  }).show();
 }
 void openDrawer(){
  Dialog drawer=new Dialog(this,android.R.style.Theme_Material_Light_Dialog_NoActionBar);
  drawer.setTitle("Inkstrip menu");
  LinearLayout content=new LinearLayout(this);content.setOrientation(1);
  content.setBackgroundColor(paper);content.setPadding(dp(16),dp(18),dp(16),dp(18));
  LinearLayout heading=new LinearLayout(this);heading.setGravity(Gravity.CENTER_VERTICAL);
  ImageView logo=new ImageView(this);logo.setImageDrawable(getApplicationInfo().loadIcon(getPackageManager()));
  heading.addView(logo,dp(42),dp(42));
  TextView title=new TextView(this);title.setText("  Inkstrip");title.setTextColor(ink);
  title.setTextSize(22);title.setTypeface(Typeface.DEFAULT_BOLD);
  heading.addView(title,new LinearLayout.LayoutParams(0,-2,1));
  Button close=action("×",paper);close.setTextSize(24);close.setContentDescription("Close menu");
  close.setOnClickListener(v->drawer.dismiss());heading.addView(close,dp(48),dp(48));
  content.addView(heading,-1,dp(64));
  drawerItem(content,drawer,"\uf303","Create label",()->{
   showEditor();scroll.smoothScrollTo(0,0);
  });
  drawerItem(content,drawer,"\uf02e","Saved labels",()->library(true));
  drawerItem(content,drawer,"\uf1da","Print history",()->library(false));
  drawerItem(content,drawer,"\uf15c","Licences",this::licences);
  ScrollView body=new ScrollView(this);body.setFillViewport(true);body.addView(content);
  drawer.setContentView(body);
  Window window=drawer.getWindow();
  window.setGravity(Gravity.LEFT);
  window.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(paper));
  window.setWindowAnimations(getResources().getIdentifier("DrawerMotion","style",getPackageName()));
  window.setDimAmount(0.42f);
  drawer.setCanceledOnTouchOutside(true);
  drawer.show();
  window.setLayout(Math.min(dp(310),getWindow().getDecorView().getWidth()*85/100),-1);
 }
 void drawerItem(LinearLayout parent,Dialog drawer,String glyph,String label,Runnable open){
  LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.CENTER_VERTICAL);
  row.setBackground(new android.graphics.drawable.RippleDrawable(
    android.content.res.ColorStateList.valueOf(0x22000000),fill(mint,14),null));
  TextView icon=new TextView(this);icon.setTypeface(symbols);icon.setText(glyph);
  icon.setTextSize(18);icon.setTextColor(ink);icon.setGravity(Gravity.CENTER);
  icon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
  row.addView(icon,dp(52),-2);
  TextView name=new TextView(this);name.setText(label);name.setTextColor(ink);
  name.setTextSize(16);name.setTypeface(Typeface.DEFAULT_BOLD);row.addView(name);
  row.setFocusable(true);row.setOnClickListener(v->{drawer.dismiss();open.run();});
  LinearLayout.LayoutParams params=new LinearLayout.LayoutParams(-1,dp(56));params.topMargin=dp(10);
  parent.addView(row,params);
 }
 void showEditor(){
  if(historyPage!=null)root.removeView(historyPage);
  historyPage=null;
  scroll.setVisibility(View.VISIBLE);footer.setVisibility(View.VISIBLE);
 }
 @Override public void onBackPressed(){
  if(historyPage!=null)showEditor();else super.onBackPressed();
 }
 void library(boolean bookmarks){
  if(historyPage!=null)showEditor();
  showingSaved=bookmarks;
  input.clearFocus();
  getSystemService(android.view.inputmethod.InputMethodManager.class)
      .hideSoftInputFromWindow(input.getWindowToken(),0);
  scroll.setVisibility(View.GONE);footer.setVisibility(View.GONE);
  historyPage=new LinearLayout(this);historyPage.setOrientation(1);
  historyPage.setPadding(dp(16),0,dp(16),dp(12));
  root.addView(historyPage,new LinearLayout.LayoutParams(-1,0,1));
  ArrayList<History> entries=bookmarks?saved.newest():History.read(prefs.getString("history-v1",""));
  TextView heading=new TextView(this);heading.setText(bookmarks?"Saved labels":"Print history");
  heading.setTextColor(ink);heading.setTextSize(22);heading.setTypeface(Typeface.DEFAULT_BOLD);
  heading.setPadding(0,dp(8),0,dp(12));historyPage.addView(heading);
  if(entries.isEmpty()){
   TextView empty=new TextView(this);empty.setText(bookmarks?"Tap the save icon beside Print label to keep a design here.":"Your last 50 sent labels will appear here.");
   empty.setTextColor(ink);empty.setPadding(0,0,0,dp(24));historyPage.addView(empty);
   Button create=action("Create label",yellow);create.setOnClickListener(v->showEditor());
   historyPage.addView(create,-1,dp(52));return;
  }
  java.text.DateFormat date=java.text.DateFormat.getDateTimeInstance(3,3);
  android.util.LruCache<Integer,Bitmap> cache=new android.util.LruCache<>(12);
  ListView list=new ListView(this);list.setDivider(null);list.setDividerHeight(dp(10));
  historyPage.addView(list,new LinearLayout.LayoutParams(-1,0,1));
  list.setAdapter(new BaseAdapter(){
   public int getCount(){return entries.size();}
   public History getItem(int i){return entries.get(i);}
   public long getItemId(int i){return i;}
   public View getView(int i,View old,ViewGroup parent){
    LinearLayout row=(LinearLayout)old;
    if(row==null){
     row=new LinearLayout(Main.this);row.setOrientation(1);
     row.setBackground(fill(mint,16));row.setPadding(dp(12),dp(10),dp(12),dp(12));
     TextView caption=new TextView(Main.this);caption.setTextColor(ink);
     caption.setTextSize(14);LinearLayout bar=new LinearLayout(Main.this);
     bar.setGravity(Gravity.CENTER_VERTICAL);
     bar.addView(caption,new LinearLayout.LayoutParams(0,-2,1));
     {
      Button remove=action("Delete",mint);
      remove.setTextColor(0xffa02527);remove.setFocusable(false);
      bar.addView(remove,-2,dp(48));
     }
     row.addView(bar,-1,-2);
     ImageView thumb=new ImageView(Main.this);thumb.setAdjustViewBounds(true);
     thumb.setMaxHeight(dp(128));row.addView(thumb,-1,-2);
    }
    History entry=getItem(i);
    String stamp=date.format(new Date(entry.time));
    LinearLayout bar=(LinearLayout)row.getChildAt(0);
    ((TextView)bar.getChildAt(0)).setText(stamp+"  ·  Tap to edit");
    {
     Button remove=(Button)bar.getChildAt(1);
     remove.setContentDescription((bookmarks?"Delete saved label ":"Delete history entry ")+entry.text+" "+names[entry.icon]+" "+stamp);
     remove.setOnClickListener(v->{
      ImageView sample=new ImageView(Main.this);
      sample.setAdjustViewBounds(true);sample.setPadding(dp(16),dp(12),dp(16),dp(12));
      sample.setImageBitmap(drawLabel(entry,false));
      new AlertDialog.Builder(Main.this).setTitle(bookmarks?"Delete saved label?":"Remove this print from history?")
       .setMessage(bookmarks?"Your current draft and print history will stay unchanged.":"Your draft and saved labels will stay unchanged.")
       .setView(sample).setNegativeButton("Cancel",null)
       .setPositiveButton("Delete",(dialog,which)->{
        if(bookmarks)saveDesign(entry,true);
        else {
         ArrayList<History> latest=History.read(prefs.getString("history-v1",""));
         if(History.removePrint(latest,entry))
          prefs.edit().putString("history-v1",History.encodePrints(latest)).apply();
        }
        entries.remove(entry);
        cache.evictAll();
        notifyDataSetChanged();
        if(entries.isEmpty())library(bookmarks);
       }).show();
     });
    }
    Bitmap image=cache.get(i);
    if(image==null){image=drawLabel(entry,false);cache.put(i,image);}
    ((ImageView)row.getChildAt(1)).setImageBitmap(image);
    row.setContentDescription("Edit "+entry.text+", "+names[entry.icon]+", "+stamp);
    return row;
   }
  });
  list.setOnItemClickListener((parent,row,i,id)->{
   showEditor();
   History h=entries.get(i);
   selected=h.icon;side=h.side;align=h.align;
   picker.setText("Choose icon  ·  "+names[selected]+"   ▾");
   paintSelection(sideRow,side);paintSelection(alignRow,align);
   face.setSelection(h.font);edge.setSelection(h.border);
   input.setText(h.text);render();scroll.smoothScrollTo(0,0);
   notice("Label restored. Tap Print label to send.");
  });
  if(bookmarks)return;
  Button clear=action("Clear history",paper);
  historyPage.addView(clear,-1,dp(48));
  clear.setOnClickListener(v->new AlertDialog.Builder(this)
    .setMessage("Delete all print history on this phone?")
    .setNegativeButton("Cancel",null)
    .setPositiveButton("Delete",(a,b)->{
      prefs.edit().remove("history-v1").apply();showEditor();library(false);
    }).show());
 }
 void licences(){
  String[] titles={"Inkstrip","D30 protocol reference","Font Awesome Free","Abril Fatface","Anton","Bebas Neue","Lobster","Pacifico"};
  String[] files={"Inkstrip-MIT","D30-MIT","icons","abrilfatface","anton","bebasneue","lobster","pacifico"};
  new AlertDialog.Builder(this).setTitle("Open-source licences").setItems(titles,(d,i)->{
   try(InputStream stream=getAssets().open(files[i]+".txt");Scanner reader=new Scanner(stream,"UTF-8")){
    String body=reader.useDelimiter("\\A").next();
    new AlertDialog.Builder(this).setTitle(titles[i]).setMessage(body).setPositiveButton("Close",null).show();
   }catch(IOException e){notice("Could not load licence");}
  }).show();
 }
 void send(BluetoothDevice device,Bitmap snapshot){
  History entry=new History(input.getText().toString(),selected,side,align,face.getSelectedItemPosition(),
      edge.getSelectedItemPosition(),System.currentTimeMillis());
  printer.setEnabled(false);print.setClickable(false);notice("Sending one label…");
  new Thread(()->{
   try{
    driver.send(device,snapshot);
    runOnUiThread(()->{
     prefs.edit().putString("history-v1",entry.prepend(prefs.getString("history-v1",""))).apply();
     finishJob("Label sent");
    });
   }catch(Exception e){finishJob("Couldn’t send. Close Print Master and check pairing. "+e.getMessage());}
  }).start();
 }
 void finishJob(String s){runOnUiThread(()->{notice(s);printer.setEnabled(true);print.setClickable(true);});}
}
