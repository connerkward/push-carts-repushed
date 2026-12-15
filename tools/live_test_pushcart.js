// KubeJS server script for the push cart live-boot test. Copy to <server>/kubejs/server_scripts/98_pushcart_test.js.
// Checks: entity + item + recipe registered; right-click grabs; cart trails a moving puller at the handle length;
// wear breaks it and it lets go; a wheel fits it back. Logs "[pc-test]" lines.
var PC_Reg = Java.loadClass('net.minecraftforge.registries.ForgeRegistries');
var PC_RL = Java.loadClass('net.minecraft.resources.ResourceLocation');
var PC_Fake = Java.loadClass('net.minecraftforge.common.util.FakePlayerFactory');
var PC_Hand = Java.loadClass('net.minecraft.world.InteractionHand');
var PC_Cond = Java.loadClass('io.github.connerkward.wagonwear.WagonCondition');
var PC_Cfg = Java.loadClass('io.github.connerkward.wagonwear.WagonWearConfig');
var PC_Forge = Java.loadClass('net.minecraftforge.common.MinecraftForge');
var PC_Spec = Java.loadClass('net.minecraftforge.event.entity.player.PlayerInteractEvent$EntityInteractSpecific');
var PC_Stack = Java.loadClass('net.minecraft.world.item.ItemStack');
var PC_Vec3 = Java.loadClass('net.minecraft.world.phys.Vec3');

var pcHoldStart = null;
var pcT = 0, pcStarted = false, pcDone = false, pcFp, pcCart, pcPhase = 'pull', pcT0 = 0, pcBrokenAt = -1;

function pcXZ(e) { var p = e.position(); return { x: p.x(), z: p.z() }; }

ServerEvents.tick(function (event) {
  var level = event.server.overworld();
  if (!level || pcDone) return;
  pcT++;
  if (pcT < 200) return; // let the server finish starting

  if (!pcStarted) {
    pcStarted = true;
    event.server.runCommandSilent('forceload add 0 0 96 96');
    var type = PC_Reg.ENTITY_TYPES.getValue(new PC_RL('tradewind_push_carts', 'push_cart'));
    var item = PC_Reg.ITEMS.getValue(new PC_RL('tradewind_push_carts', 'push_cart'));
    var recipe = event.server.getRecipeManager().byKey(new PC_RL('tradewind_push_carts', 'push_cart')).isPresent();
    console.info('[pc-test] entityType=' + (type != null) + ' item=' + (item != null) + ' recipe=' + recipe + ' -> ' + (type != null && item != null && recipe ? 'PASS' : 'FAIL'));
    pcFp = PC_Fake.getMinecraft(level);
    pcFp.setPos(8, -60, 8);
    pcCart = type.create(level);
    pcCart.setPos(8, -60, 12);
    level.addFreshEntity(pcCart);
    console.info('[pc-test] grab result=' + pcCart.interact(pcFp, PC_Hand.MAIN_HAND) + ' pulled=' + pcCart.isPulled());
    pcT0 = pcT;
    return;
  }

  var k = pcT - pcT0;
  if (pcPhase === 'pull') {
    // puller walks +z at 0.2 blocks/tick for 150 ticks
    pcFp.setPos(8, -60, 8 + 0.2 * k);
    if (k % 50 === 0) {
      var c = pcXZ(pcCart);
      console.info('[pc-test] t=' + k + ' puller z=' + (8 + 0.2 * k).toFixed(1) + ' cart z=' + c.z.toFixed(1) + ' gap=' + (8 + 0.2 * k - c.z).toFixed(2) + ' wear=' + PC_Cond.wear(pcCart).toFixed(1));
    }
    if (PC_Cond.broken(pcCart) && pcBrokenAt < 0) {
      pcBrokenAt = k;
      console.info('[pc-test] BROKEN at t=' + k + ' pulled=' + pcCart.isPulled() + ' cartZ=' + pcXZ(pcCart).z.toFixed(1));
    }
    if (k === 100) {
      var g = (8 + 0.2 * 100) - pcXZ(pcCart).z;
      console.info('[pc-test] pull end: gap=' + g.toFixed(2) + ' (handle 2.2) pulled=' + pcCart.isPulled() + ' wear=' + PC_Cond.wear(pcCart).toFixed(2) + ' -> ' + (Math.abs(g - 2.2) < 0.6 ? 'PASS' : 'FAIL'));
      PC_Cfg.BLOCKS_PER_POINT.set(0.05); // now wear it out quickly
    }
    if (pcBrokenAt >= 0 && k >= pcBrokenAt + 5) {
      pcPhase = 'hold'; pcT0 = pcT;
      pcHoldStart = pcXZ(pcCart);
    }
  } else if (pcPhase === 'hold') {
    pcFp.setPos(8, -60, pcFp.position().z() + 0.2); // keep walking the puller away; a broken cart must not follow
    if (k >= 60) {
      var h = pcXZ(pcCart);
      var moved = Math.hypot(h.x - pcHoldStart.x, h.z - pcHoldStart.z);
      console.info('[pc-test] HOLD broken=' + PC_Cond.broken(pcCart) + ' pulled=' + pcCart.isPulled() + ' moved=' + moved.toFixed(3) + ' -> ' + (PC_Cond.broken(pcCart) && !pcCart.isPulled() && moved < 0.3 ? 'PASS' : 'FAIL'));
      var wheel = new PC_Stack(PC_Reg.ITEMS.getValue(new PC_RL('icys-better-horses', 'wheel')), 2);
      pcFp.setItemInHand(PC_Hand.MAIN_HAND, wheel);
      var ev = new PC_Spec(pcFp, PC_Hand.MAIN_HAND, pcCart, new PC_Vec3(0, 0, 0));
      PC_Forge.EVENT_BUS.post(ev);
      console.info('[pc-test] FIT canceled=' + ev.isCanceled() + ' wear=' + PC_Cond.wear(pcCart) + ' broken=' + PC_Cond.broken(pcCart) + ' wheelsLeft=' + pcFp.getItemInHand(PC_Hand.MAIN_HAND).getCount());
      pcDone = true;
      console.info('[pc-test] DONE');
    }
  }
});
